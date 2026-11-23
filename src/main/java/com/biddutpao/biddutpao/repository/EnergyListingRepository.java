package com.biddutpao.biddutpao.repository;

import com.biddutpao.biddutpao.domain.EnergyListing;
import com.biddutpao.biddutpao.domain.EnergySource;
import com.biddutpao.biddutpao.domain.ListingStatus;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EnergyListingRepository extends JpaRepository<EnergyListing, Long> {

    List<EnergyListing> findByStatusOrderByCreatedAtDesc(ListingStatus status);

    List<EnergyListing> findByStatusAndSourceOrderByCreatedAtDesc(ListingStatus status, EnergySource source);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from EnergyListing l where l.id = :id")
    Optional<EnergyListing> findByIdForUpdate(@Param("id") Long id);
}
