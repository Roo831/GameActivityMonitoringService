package com.poptsov.gameactivitymonitoringservice.repository;

import com.poptsov.gameactivitymonitoringservice.model.ActivityEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActivityEventRepository extends JpaRepository<ActivityEventEntity, Long> {

    @Query("SELECT e FROM ActivityEventEntity e WHERE e.game = :game AND e.nickname = :nickname AND e.timestamp BETWEEN :start AND :end ORDER BY e.timestamp ASC")
    List<ActivityEventEntity> findByGameAndNicknameAndPeriod(
            @Param("game") String game,
            @Param("nickname") String nickname,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT DISTINCT e.nickname FROM ActivityEventEntity e WHERE e.game = :game AND e.timestamp BETWEEN :start AND :end ORDER BY e.nickname ASC")
    List<String> findDistinctNicknamesByGameAndPeriod(
            @Param("game") String game,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("SELECT e FROM ActivityEventEntity e WHERE e.game = :game AND e.timestamp BETWEEN :start AND :end ORDER BY e.timestamp ASC")
    List<ActivityEventEntity> findByGameAndPeriod(
            @Param("game") String game,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
