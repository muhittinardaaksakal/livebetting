package com.livebetting.livebetting.repository;


import com.livebetting.livebetting.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    // no extra methods needed for basic CRUD
    /**
     * Find a match by home and away team names.
     * Used for API endpoints that identify matches by team names instead of IDs.
     */
    Optional<Match> findByHomeTeamAndAwayTeam(String homeTeam, String awayTeam);
}

