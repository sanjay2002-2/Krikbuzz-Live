package com.example.krikbuzz.match;

import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ChatRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findTop30ByOrderByIdDesc();

    @Query("select u.name from User u where u.id = :id")
    String userName(@Param("id") Long id);
}
