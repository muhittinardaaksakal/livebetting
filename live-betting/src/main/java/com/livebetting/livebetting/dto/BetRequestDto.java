// DTO for bet requests (input)
package com.livebetting.livebetting.dto;

import com.livebetting.livebetting.entity.BetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BetRequestDto {

    private BetType type;


    private BigDecimal stake;
}
