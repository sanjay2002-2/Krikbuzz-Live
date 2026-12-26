package com.example.krikbuzz.match;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BallRepository extends JpaRepository<Ball, Long> {
    Optional<Ball> findTopByMatchIdOrderBySeqDesc(String matchId);
    List<Ball> findByMatchIdAndCycleAndInningsAndOverNo(String matchId, int cycle, int innings, int overNo);
    List<Ball> findByMatchIdAndCycle(String matchId, int cycle);
    List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeq(String matchId, long seq);
}
