package com.livebetting.livebetting.service;

import com.livebetting.livebetting.dto.CreateMatchDto;
import com.livebetting.livebetting.dto.MatchDto;
import com.livebetting.livebetting.dto.MatchHistoryDto;
import com.livebetting.livebetting.entity.Match;
import com.livebetting.livebetting.entity.OddsHistory;
import com.livebetting.livebetting.repository.MatchRepository;
import com.livebetting.livebetting.repository.OddsHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MatchService {
    private final MatchRepository matchRepo;
    private final OddsHistoryRepository oddsRepo;
    private final OddsService oddsService;
    @Autowired
    public MatchService(MatchRepository matchRepo,
                        OddsHistoryRepository oddsRepo, OddsService oddsService) {
        this.matchRepo = matchRepo;
        this.oddsRepo  = oddsRepo;
        this.oddsService = oddsService;
    }
    @Transactional
    public MatchDto createMatch(CreateMatchDto createRequest) {
        Match match = Match.builder()
                .league(createRequest.getLeague())
                .homeTeam(createRequest.getHomeTeam())
                .awayTeam(createRequest.getAwayTeam())
                .startTime(createRequest.getStartTime())
                .build();

        Match saved = matchRepo.save(match);

        // Seed initial odds
        OddsHistory initial = oddsService.generateInitialOdds(saved);
        return MatchDto.from(saved, initial);
    }

    /** Return all matches with their latest odds (no IDs exposed). */
    @Transactional(readOnly = true)
    public List<MatchDto> listMatches() {
        return matchRepo.findAll().stream()
                .map(match -> {
                    OddsHistory latest = oddsRepo.findTopByMatchIdOrderByTimestampDesc(match.getId())
                            .orElse(null);
                    return MatchDto.from(match, latest);
                })
                .collect(Collectors.toList());
    }

    /** Find match by team names (since we don't expose IDs). */
    public Optional<Match> findMatchByTeams(String homeTeam, String awayTeam) {
        return matchRepo.findByHomeTeamAndAwayTeam(homeTeam, awayTeam);
    }

    /** Get match history by team names. */
    @Transactional(readOnly = true)
    public Optional<MatchHistoryDto> getMatchHistory(String homeTeam, String awayTeam) {
        return findMatchByTeams(homeTeam, awayTeam)
                .map(MatchHistoryDto::from);
    }
}