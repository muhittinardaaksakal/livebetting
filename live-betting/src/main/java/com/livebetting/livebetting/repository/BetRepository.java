package com.livebetting.livebetting.repository;

import com.livebetting.livebetting.entity.Bet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BetRepository extends JpaRepository<Bet, Long> {
    /** Count how many bets have been placed on a match */
    long countByMatchId(Long matchId);
}
