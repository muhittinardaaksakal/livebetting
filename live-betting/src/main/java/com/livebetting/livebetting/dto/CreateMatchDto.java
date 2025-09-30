// DTO for creating matches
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
public class CreateMatchDto {

    private String league;

    private String homeTeam;

    private String awayTeam;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant startTime;
}