package com.example.krikbuzz.match;

import java.util.List;
import org.springframework.data.jpa.repository.*;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {
    interface Row { String getName(); Long getPoints(); }

    boolean existsByUserIdAndCycleAndInningsAndOverNo(Long userId, int cycle, int innings, int overNo);

    List<Prediction> findByCycleAndInningsAndOverNo(int cycle, int innings, int overNo);

    @Query("select u.name as name, sum(p.points) as points from Prediction p, User u "
            + "where u.id = p.userId and p.points is not null "
            + "group by u.id, u.name order by sum(p.points) desc, u.name limit 20")
    List<Row> leaderboard();
}
