package com.livebetting.livebetting.service;

import com.livebetting.livebetting.dto.BetConfirmationDto;
import com.livebetting.livebetting.dto.BetRequestDto;
import com.livebetting.livebetting.entity.Bet;
import com.livebetting.livebetting.entity.BetType;
import com.livebetting.livebetting.entity.Match;
import com.livebetting.livebetting.entity.OddsHistory;
import com.livebetting.livebetting.repository.BetRepository;
import com.livebetting.livebetting.repository.MatchRepository;
import com.livebetting.livebetting.repository.OddsHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BetService {
    private final BetRepository betRepo;
    private final OddsHistoryRepository oddsRepo;
    private final MatchRepository matchRepo;
    private static final BigDecimal MIN_STAKE = BigDecimal.valueOf(1.00);     // $1 minimum
    private static final BigDecimal MAX_STAKE = BigDecimal.valueOf(10_000.00); // $10,000 maximum

    @Autowired
    public BetService(BetRepository betRepo,
                      OddsHistoryRepository oddsRepo, MatchRepository matchRepo) {
        this.betRepo = betRepo;
        this.oddsRepo = oddsRepo;
        this.matchRepo = matchRepo;
    }
    /**
     * Place up to 500 bets atomically.
     * Returns bet confirmations with locked-in odds.
     */
    @Transactional(timeout = 2)
    public List<BetConfirmationDto> placeBets(Long matchId, List<BetRequestDto> betRequests) {
        // 1) Verify match exists
        Match match = matchRepo.findById(matchId)
                .orElseThrow(() -> new EntityNotFoundException("Match not found"));

        // 2) Check total-bets limit
        long existing = betRepo.countByMatchId(matchId);
        if (existing + betRequests.size() > 500) {
            throw new IllegalStateException("Cannot exceed 500 total bets on this match");
        }

        // 3) Freeze latest odds snapshot
        OddsHistory latest = oddsRepo.findTopByMatchIdOrderByTimestampDesc(matchId)
                .orElseThrow(() -> new EntityNotFoundException("No odds found"));

        Instant start = Instant.now();

        // 4) Process each bet request
        return betRequests.stream().map(request -> {
            // 4a) Check overall timeout (1.9s guard)
            if (Duration.between(start, Instant.now()).toMillis() > 1_900) {
                throw new RuntimeException("Timeout placing bets");
            }

            BigDecimal stake = request.getStake();

            // 4b) Enforce minimum stake
            if (stake.compareTo(MIN_STAKE) < 0) {
                throw new IllegalArgumentException(
                        "Each bet must be at least " + MIN_STAKE);
            }

            // 4c) Enforce maximum stake
            if (stake.compareTo(MAX_STAKE) > 0) {
                throw new IllegalArgumentException(
                        "Each bet cannot exceed " + MAX_STAKE);
            }

            // 4d) Build and save the Bet
            Bet bet = Bet.builder()
                    .match(match)
                    .type(request.getType())
                    .stake(stake)
                    .oddAtBetTime(pickOdd(latest, request.getType()))
                    .build();

            Bet saved = betRepo.save(bet);

            // 4e) Return confirmation DTO
            return BetConfirmationDto.from(saved);
        }).collect(Collectors.toList());
    }


    private BigDecimal pickOdd(OddsHistory oh, BetType type) {
        return switch (type) {
            case HOME -> oh.getOddHome();
            case DRAW -> oh.getOddDraw();
            case AWAY -> oh.getOddAway();
        };
    }
}