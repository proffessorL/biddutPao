package com.biddutpao.biddutpao.web.api;

import com.biddutpao.biddutpao.domain.EnergyListing;
import com.biddutpao.biddutpao.domain.EnergySource;
import com.biddutpao.biddutpao.security.SecurityUtils;
import com.biddutpao.biddutpao.service.MarketplaceService;
import com.biddutpao.biddutpao.web.dto.CreateListingRequest;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/listings")
public class MarketplaceApiController {

    private final MarketplaceService marketplaceService;

    public MarketplaceApiController(MarketplaceService marketplaceService) {
        this.marketplaceService = marketplaceService;
    }

    @GetMapping
    public ResponseEntity<List<EnergyListing>> getActiveListings(
            @RequestParam(required = false) EnergySource source,
            @RequestParam(required = false) BigDecimal maxUnitTariff) {
        return ResponseEntity.ok(marketplaceService.getActiveListings(source, maxUnitTariff));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnergyListing> getListing(@PathVariable Long id) {
        return ResponseEntity.ok(marketplaceService.getListingById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<EnergyListing> createListing(
            @RequestParam(required = false) Long prosumerId,
            @Valid @RequestBody CreateListingRequest request) {
        EnergyListing listing = marketplaceService.createListing(SecurityUtils.resolveProsumerId(prosumerId), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(listing);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<EnergyListing> cancelListing(
            @PathVariable Long id,
            @RequestParam(required = false) Long prosumerId) {
        EnergyListing listing = marketplaceService.cancelListing(SecurityUtils.resolveProsumerId(prosumerId), id);
        return ResponseEntity.ok(listing);
    }
}
