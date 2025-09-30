package com.livebetting.livebetting.service;

import com.livebetting.livebetting.dto.OddsUpdateDto;
import com.livebetting.livebetting.entity.OddsHistory;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@Slf4j
public class SseService {
    private final ConcurrentHashMap<Long, List<SseEmitter>> subs = new ConcurrentHashMap<>();

    /** Client calls subscribe to get a never‐timing‐out SSE stream. */
    public SseEmitter subscribe(Long matchId) {
        SseEmitter emitter = new SseEmitter(0L);
        subs.computeIfAbsent(matchId, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> subs.get(matchId).remove(emitter));
        emitter.onTimeout(() -> subs.get(matchId).remove(emitter));

        return emitter;
    }

    /** Internal: push a new odds update DTO to all subscribers (no IDs exposed). */
    public void emit(Long matchId, OddsHistory oddsHistory) throws IOException {
        List<SseEmitter> list = subs.getOrDefault(matchId, List.of());

        // Convert to DTO before sending (removes internal ID)
        OddsUpdateDto oddsUpdate = OddsUpdateDto.from(oddsHistory);

        for (SseEmitter em : list) {
            try {
                em.send(oddsUpdate, MediaType.APPLICATION_JSON);
            } catch (IOException e) {
                log.warn("Failed to send SSE for match {}", matchId, e);
                em.completeWithError(e);
            }
        }
    }
}