package com.biddutpao.repository;

import com.biddutpao.domain.entity.Prosumer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProsumerRepository extends JpaRepository<Prosumer, Long> {

    Optional<Prosumer> findByNodeId(String nodeId);

    Optional<Prosumer> findByEmail(String email);

    Optional<Prosumer> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Optional<Prosumer> findFirstByOrderByIdAsc();
}
