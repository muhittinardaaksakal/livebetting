package com.livebetting.livebetting.service;

import com.livebetting.livebetting.entity.Match;
import com.livebetting.livebetting.entity.OddsHistory;
import com.livebetting.livebetting.repository.MatchRepository;
import com.livebetting.livebetting.repository.OddsHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Random;

@Service
public class OddsService {
    private static final BigDecimal OVERROUND_TARGET = BigDecimal.valueOf(1.10); // 10% edge
    private final MatchRepository matchRepo;
    private final OddsHistoryRepository oddsRepo;
    private final SseService sseService;
    private final Random rnd = new Random();

    @Autowired
    public OddsService(MatchRepository matchRepo,
                       OddsHistoryRepository oddsRepo,
                       SseService sseService) {
        this.matchRepo = matchRepo;
        this.oddsRepo  = oddsRepo;
        this.sseService = sseService;
    }

    @Scheduled(fixedRate = 1_000)
    public void updateOdds() {
        List<Match> matches = matchRepo.findAll();
        for (Match m : matches) {
            OddsHistory last = oddsRepo
                    .findTopByMatchIdOrderByTimestampDesc(m.getId())
                    .orElseThrow(); // should always exist

            // 1) Random fluctuation ±5%
            BigDecimal rawHome = fluctuate(last.getOddHome());
            BigDecimal rawDraw = fluctuate(last.getOddDraw());
            BigDecimal rawAway = fluctuate(last.getOddAway());

            // 2) Enforce house edge
            BigDecimal[] adjusted = enforceOverround(rawHome, rawDraw, rawAway);
            BigDecimal newHome = adjusted[0];
            BigDecimal newDraw = adjusted[1];
            BigDecimal newAway = adjusted[2];

            // 3) Persist & emit
            OddsHistory next = OddsHistory.builder()
                    .match(m)
                    .timestamp(Instant.now())
                    .oddHome(newHome)
                    .oddDraw(newDraw)
                    .oddAway(newAway)
                    .build();
            oddsRepo.save(next);

            try {
                sseService.emit(m.getId(), next);
            } catch (IOException e) {
                // log & ignore
            }
        }
    }

    private BigDecimal fluctuate(BigDecimal base) {
        BigDecimal delta = base.multiply(
                BigDecimal.valueOf((rnd.nextDouble() - 0.5) * 0.1)
        );
        BigDecimal result = base.add(delta).max(BigDecimal.valueOf(1.01));
        return result.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Scales raw odds so that their implied probabilities
     * sum to OVERROUND_TARGET (e.g. 1.05 for 5% edge).
     */
    private BigDecimal[] enforceOverround(BigDecimal h, BigDecimal d, BigDecimal a) {
        // 1) compute implied probabilities to high precision
        BigDecimal pH = BigDecimal.ONE.divide(h, 8, RoundingMode.HALF_UP);
        BigDecimal pD = BigDecimal.ONE.divide(d, 8, RoundingMode.HALF_UP);
        BigDecimal pA = BigDecimal.ONE.divide(a, 8, RoundingMode.HALF_UP);
        BigDecimal sumP = pH.add(pD).add(pA);

        // 2) scale factor = Σtarget / Σraw
        BigDecimal scale = OVERROUND_TARGET.divide(sumP, 8, RoundingMode.HALF_UP);

        // 3) adjusted probabilities
        BigDecimal pH2 = pH.multiply(scale);
        BigDecimal pD2 = pD.multiply(scale);
        BigDecimal pA2 = pA.multiply(scale);

        // 4) back to odds, rounded to two decimals
        BigDecimal newH = BigDecimal.ONE.divide(pH2, 2, RoundingMode.HALF_UP);
        BigDecimal newD = BigDecimal.ONE.divide(pD2, 2, RoundingMode.HALF_UP);
        BigDecimal newA = BigDecimal.ONE.divide(pA2, 2, RoundingMode.HALF_UP);

        return new BigDecimal[]{newH, newD, newA};
    }
    @Transactional
    public OddsHistory generateInitialOdds(Match match) {
        // pick starting “raw” odds in reasonable ranges
        BigDecimal rawHome = BigDecimal.valueOf(1.4 + rnd.nextDouble() * 1.1)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal rawDraw = BigDecimal.valueOf(2.5 + rnd.nextDouble() * 1.0)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal rawAway = BigDecimal.valueOf(1.8 + rnd.nextDouble() * 1.2)
                .setScale(2, RoundingMode.HALF_UP);

        // enforce your 10% overround
        BigDecimal[] adjusted = enforceOverround(rawHome, rawDraw, rawAway);

        OddsHistory first = OddsHistory.builder()
                .match(match)
                .timestamp(Instant.now())
                .oddHome(adjusted[0])
                .oddDraw(adjusted[1])
                .oddAway(adjusted[2])
                .build();

        return oddsRepo.save(first);
    }
}
