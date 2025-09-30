package com.livebetting.livebetting.service;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.livebetting.livebetting.dto.BetRequestDto;
import com.livebetting.livebetting.entity.Bet;
import com.livebetting.livebetting.entity.Match;
import com.livebetting.livebetting.entity.OddsHistory;
import com.livebetting.livebetting.entity.BetType;
import com.livebetting.livebetting.repository.BetRepository;
import com.livebetting.livebetting.repository.MatchRepository;
import com.livebetting.livebetting.repository.OddsHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class BetServiceTest {

    @Mock MatchRepository            matchRepo;
    @Mock BetRepository              betRepo;
    @Mock OddsHistoryRepository      oddsRepo;
    @InjectMocks BetService          betService;

    private Match match;
    private OddsHistory odds;

    @BeforeEach
    void setup() {
        // 1) build a dummy Match
        match = Match.builder()
                .id(1L)
                .league("Test")
                .homeTeam("A")
                .awayTeam("B")
                .startTime(Instant.now())
                .build();

        // 2) build a dummy OddsHistory
        odds = OddsHistory.builder()
                .id(10L)
                .match(match)
                .timestamp(Instant.now())
                .oddHome(BigDecimal.valueOf(2.00))
                .oddDraw(BigDecimal.valueOf(3.00))
                .oddAway(BigDecimal.valueOf(6.00))
                .build();
    }

    @Test
    void rejects_When_totalExceeds500() {
        // Setup stubs for this specific test - only what's needed
        when(matchRepo.findById(1L)).thenReturn(Optional.of(match));
        when(betRepo.countByMatchId(1L)).thenReturn(498L);
        // No need to stub oddsRepo or betRepo.save since we expect early failure

        // prepare 3 new bets → would total 501
        List<BetRequestDto> requests = List.of(
                new BetRequestDto(BetType.HOME, BigDecimal.TEN),
                new BetRequestDto(BetType.DRAW, BigDecimal.TEN),
                new BetRequestDto(BetType.AWAY, BigDecimal.TEN)
        );

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> betService.placeBets(1L, requests)
        );
        assertEquals("Cannot exceed 500 total bets on this match", ex.getMessage());
    }

    @Test
    void timesOut_When_processingTakesTooLong() {
        // Setup stubs for this specific test
        when(matchRepo.findById(1L)).thenReturn(Optional.of(match));
        when(betRepo.countByMatchId(1L)).thenReturn(0L);
        when(oddsRepo.findTopByMatchIdOrderByTimestampDesc(1L)).thenReturn(Optional.of(odds));

        // Create enough bet requests that processing will exceed the 1.9s timeout
        List<BetRequestDto> requests = List.of(
                new BetRequestDto(BetType.HOME, BigDecimal.TEN),
                new BetRequestDto(BetType.DRAW, BigDecimal.TEN),
                new BetRequestDto(BetType.AWAY, BigDecimal.TEN)
        );

        // Make save() take enough time that by the 3rd bet, the timeout check fails
        // 1st bet: check at ~0ms (pass) -> 1000ms sleep
        // 2nd bet: check at ~1000ms (pass) -> 1000ms sleep
        // 3rd bet: check at ~2000ms (fail - exceeds 1900ms)
        when(betRepo.save(any(Bet.class))).thenAnswer(invocation -> {
            try {
                Thread.sleep(1000); // 1 second per bet
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
            return invocation.getArgument(0);
        });

        // Expect the service's own timeout exception
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                betService.placeBets(1L, requests)
        );
        assertEquals("Timeout placing bets", ex.getMessage());
    }
}