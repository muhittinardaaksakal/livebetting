package com.livebetting.livebetting.repository;

import com.livebetting.livebetting.entity.OddsHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OddsHistoryRepository extends JpaRepository<OddsHistory, Long> {
    /** Latest odds snapshot for a match */
    Optional<OddsHistory> findTopByMatchIdOrderByTimestampDesc(Long matchId);

    /** Full history for a match, oldest→newest */
    List<OddsHistory> findByMatchIdOrderByTimestampAsc(Long matchId);
}
