// DTO for streaming live odds updates (no internal IDs)
package com.livebetting.livebetting.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OddsUpdateDto {
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant timestamp;

    private BigDecimal oddHome;
    private BigDecimal oddDraw;
    private BigDecimal oddAway;

    // Static factory method to create from entity
    public static OddsUpdateDto from(com.livebetting.livebetting.entity.OddsHistory oddsHistory) {
        return OddsUpdateDto.builder()
                .timestamp(oddsHistory.getTimestamp())
                .oddHome(oddsHistory.getOddHome())
                .oddDraw(oddsHistory.getOddDraw())
                .oddAway(oddsHistory.getOddAway())
                .build();
    }
}