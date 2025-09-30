// DTO for match information in listings
package com.livebetting.livebetting.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchDto {
    private String league;
    private String homeTeam;
    private String awayTeam;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant startTime;

    // Current odds (latest snapshot)
    private OddsUpdateDto currentOdds;

    // Static factory method to create from entity
    public static MatchDto from(com.livebetting.livebetting.entity.Match match,
                                com.livebetting.livebetting.entity.OddsHistory latestOdds) {
        return MatchDto.builder()
                .league(match.getLeague())
                .homeTeam(match.getHomeTeam())
                .awayTeam(match.getAwayTeam())
                .startTime(match.getStartTime())
                .currentOdds(latestOdds != null ? OddsUpdateDto.from(latestOdds) : null)
                .build();
    }
}
