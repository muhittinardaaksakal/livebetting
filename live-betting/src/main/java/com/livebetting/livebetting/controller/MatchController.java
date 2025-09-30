package com.livebetting.livebetting.controller;

import com.livebetting.livebetting.dto.CreateMatchDto;
import com.livebetting.livebetting.dto.MatchDto;
import com.livebetting.livebetting.dto.MatchHistoryDto;
import com.livebetting.livebetting.service.MatchService;
import com.livebetting.livebetting.service.SseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {
    private final MatchService matchService;
    private final SseService sseService;

    /** Add a new match. */
    @PostMapping
    public ResponseEntity<MatchDto> createMatch( @RequestBody CreateMatchDto createRequest) {
        MatchDto created = matchService.createMatch(createRequest);
        return ResponseEntity.ok(created);
    }

    /** List all matches with their current odds (no IDs exposed). */
    @GetMapping
    public List<MatchDto> listMatches() {
        return matchService.listMatches();
    }

    /** Get full odds history for a match (by teams since no ID exposed). */
    @GetMapping("/{homeTeam}/vs/{awayTeam}/history")
    public ResponseEntity<MatchHistoryDto> getMatchHistory(
            @PathVariable String homeTeam,
            @PathVariable String awayTeam) {
        return matchService.getMatchHistory(homeTeam, awayTeam)
                .map(history -> ResponseEntity.ok(history))
                .orElse(ResponseEntity.notFound().build());
    }

    /** SSE endpoint: subscribe to live odds updates for a match. */
    @GetMapping(path = "/{homeTeam}/vs/{awayTeam}/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> streamMatchOdds(
            @PathVariable String homeTeam,
            @PathVariable String awayTeam) {
        return matchService.findMatchByTeams(homeTeam, awayTeam)
                .map(match -> ResponseEntity.ok(sseService.subscribe(match.getId())))
                .orElse(ResponseEntity.notFound().build());
    }
}