package com.poptsov.gameactivitymonitoringservice.repository;

import com.poptsov.gameactivitymonitoringservice.model.StrongSignals;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StrongSignalsRepository extends JpaRepository<StrongSignals, Long> {
}
