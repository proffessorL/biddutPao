package com.biddutpao.biddutpao.service;

import com.biddutpao.biddutpao.domain.EnergyListing;
import com.biddutpao.biddutpao.domain.EnergySource;
import com.biddutpao.biddutpao.domain.ListingStatus;
import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.exception.ListingUnavailableException;
import com.biddutpao.biddutpao.exception.ResourceNotFoundException;
import com.biddutpao.biddutpao.repository.EnergyListingRepository;
import com.biddutpao.biddutpao.repository.ProsumerRepository;
import com.biddutpao.biddutpao.web.dto.CreateListingRequest;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MarketplaceService {

    private final EnergyListingRepository listingRepository;
    private final ProsumerRepository prosumerRepository;

    public MarketplaceService(EnergyListingRepository listingRepository, ProsumerRepository prosumerRepository) {
        this.listingRepository = listingRepository;
        this.prosumerRepository = prosumerRepository;
    }

    @Transactional(readOnly = true)
    public List<EnergyListing> getActiveListings(EnergySource filterSource, BigDecimal maxUnitTariff) {
        List<EnergyListing> listings = filterSource == null
                ? listingRepository.findByStatusOrderByCreatedAtDesc(ListingStatus.ACTIVE)
                : listingRepository.findByStatusAndSourceOrderByCreatedAtDesc(ListingStatus.ACTIVE, filterSource);
        if (maxUnitTariff == null) {
            return listings;
        }
        return listings.stream()
                .filter(listing -> listing.getUnitTariff().compareTo(maxUnitTariff) <= 0)
                .toList();
    }

    @Transactional(readOnly = true)
    public EnergyListing getListingById(Long id) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + id));
    }

    @Transactional
    public EnergyListing createListing(Long prosumerId, CreateListingRequest dto) {
        Prosumer seller = prosumerRepository.findById(prosumerId)
                .orElseThrow(() -> new ResourceNotFoundException("Prosumer not found: " + prosumerId));
        requireValidListing(dto);

        if (seller.getCurrentSurplusKwh() == null
                || seller.getCurrentSurplusKwh().compareTo(dto.totalKwh()) < 0) {
            throw new IllegalStateException(
                    "Seller surplus " + seller.getCurrentSurplusKwh() + " kWh is less than listing " + dto.totalKwh()
                            + " kWh");
        }

        seller.setCurrentSurplusKwh(seller.getCurrentSurplusKwh().subtract(dto.totalKwh()));

        EnergyListing listing = new EnergyListing();
        listing.setSeller(seller);
        listing.setSource(dto.source());
        listing.setTotalKwh(dto.totalKwh());
        listing.setAvailableKwh(dto.totalKwh());
        listing.setUnitTariff(dto.unitTariff());
        listing.setStartTime(dto.startTime());
        listing.setEndTime(dto.endTime());
        listing.setStatus(ListingStatus.ACTIVE);
        return listingRepository.save(listing);
    }

    @Transactional
    public EnergyListing cancelListing(Long prosumerId, Long listingId) {
        EnergyListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + listingId));
        if (!listing.getSeller().getId().equals(prosumerId)) {
            throw new IllegalStateException("Only the seller can cancel listing " + listingId);
        }
        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new IllegalStateException("Listing " + listingId + " is already " + listing.getStatus());
        }

        listing.setStatus(ListingStatus.CANCELLED);
        Prosumer seller = listing.getSeller();
        seller.setCurrentSurplusKwh(seller.getCurrentSurplusKwh().add(listing.getAvailableKwh()));
        return listing;
    }

    private void requireValidListing(CreateListingRequest dto) {
        if (dto.startTime() != null && dto.endTime() != null && dto.startTime().isAfter(dto.endTime())) {
            throw new IllegalArgumentException("Listing start time must be before end time");
        }
    }
}
