// DTO for historical odds data
package com.livebetting.livebetting.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchHistoryDto {
    private String league;
    private String homeTeam;
    private String awayTeam;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant startTime;

    // All historical odds snapshots
    private List<OddsUpdateDto> oddsHistory;

    // Static factory method to create from entity
    public static MatchHistoryDto from(com.livebetting.livebetting.entity.Match match) {
        return MatchHistoryDto.builder()
                .league(match.getLeague())
                .homeTeam(match.getHomeTeam())
                .awayTeam(match.getAwayTeam())
                .startTime(match.getStartTime())
                .oddsHistory(match.getOddsHistory().stream()
                        .map(OddsUpdateDto::from)
                        .collect(Collectors.toList()))
                .build();
    }
}
