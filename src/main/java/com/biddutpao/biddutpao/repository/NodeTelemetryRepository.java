package com.biddutpao.biddutpao.repository;

import com.biddutpao.biddutpao.domain.NodeTelemetry;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NodeTelemetryRepository extends JpaRepository<NodeTelemetry, Long> {

    Optional<NodeTelemetry> findTopByNodeIdOrderByRecordedAtDesc(String nodeId);
}
