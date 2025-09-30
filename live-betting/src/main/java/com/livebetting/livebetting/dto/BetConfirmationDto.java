package com.livebetting.livebetting.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.livebetting.livebetting.entity.BetType;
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
public class BetConfirmationDto {
    private BetType type;
    private BigDecimal stake;
    private BigDecimal oddAtBetTime;
    private BigDecimal potentialWinning;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant placedAt;

    // Static factory method to create from entity
    public static BetConfirmationDto from(com.livebetting.livebetting.entity.Bet bet) {
        BigDecimal potentialWinning = bet.getStake().multiply(bet.getOddAtBetTime());

        return BetConfirmationDto.builder()
                .type(bet.getType())
                .stake(bet.getStake())
                .oddAtBetTime(bet.getOddAtBetTime())
                .potentialWinning(potentialWinning)
                .placedAt(Instant.now()) // or get from bet if you add timestamp
                .build();
    }
}
