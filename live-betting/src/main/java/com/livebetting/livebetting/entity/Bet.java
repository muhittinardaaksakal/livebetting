package com.livebetting.livebetting.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * A single bet placed by a user on a match.
 */
@Entity
@Table(name = "bets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bet {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id")
    @ToString.Exclude @EqualsAndHashCode.Exclude
    private Match match;

    /**
     * Which outcome the user chose.
     */
    @Enumerated(EnumType.STRING)
    private BetType type;

    /**
     * How much the user staked.
     */
    private BigDecimal stake;

    /**
     * The frozen odds at the moment the bet was placed.
     */
    private BigDecimal oddAtBetTime;
}
