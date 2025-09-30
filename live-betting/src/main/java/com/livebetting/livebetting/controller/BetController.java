// Updated BetController
package com.livebetting.livebetting.controller;

import com.livebetting.livebetting.dto.BetConfirmationDto;
import com.livebetting.livebetting.dto.BetRequestDto;
import com.livebetting.livebetting.service.BetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches/{matchId}/bets")
@RequiredArgsConstructor
public class BetController {
    private final BetService betService;

    /**
     * Place multiple bets on a match.
     * Returns confirmation with locked-in odds for each bet.
     */
    @PostMapping
    public ResponseEntity<List<BetConfirmationDto>> placeBets(
            @PathVariable Long matchId,
            @RequestBody List<BetRequestDto> betRequests) {

        List<BetConfirmationDto> confirmations = betService.placeBets(matchId, betRequests);
        return ResponseEntity.ok(confirmations);
    }
}
