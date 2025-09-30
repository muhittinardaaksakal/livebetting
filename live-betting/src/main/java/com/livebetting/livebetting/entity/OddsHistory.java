package com.livebetting.livebetting.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.math.BigDecimal;

/**
 * A single snapshot of odds for a match, generated every second.
 */
@Entity
@Table(name = "odds_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OddsHistory {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id")
    @ToString.Exclude @EqualsAndHashCode.Exclude
    @JsonBackReference
    private Match match;

    /**
     * When this snapshot was taken.
     */
    private Instant timestamp;

    private BigDecimal oddHome;
    private BigDecimal oddDraw;
    private BigDecimal oddAway;
}
