package com.livebetting.livebetting.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

/**
 * A Match that users can bet on.
 */
@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {
    @Id @GeneratedValue
    private Long id;

    private String league;
    private String homeTeam;
    private String awayTeam;

    /**
     * When the match starts.
     */
    private Instant startTime;

    /**
     * All odds snapshots for this match, in chronological order.
     */
    @OneToMany(mappedBy = "match",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    @Builder.Default
    @JsonManagedReference
    private List<OddsHistory> oddsHistory = new ArrayList<>();

    /**
     * All bets placed on this match.
     */
    @OneToMany(mappedBy = "match",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    @Builder.Default
    private List<Bet> bets = new ArrayList<>();
}
