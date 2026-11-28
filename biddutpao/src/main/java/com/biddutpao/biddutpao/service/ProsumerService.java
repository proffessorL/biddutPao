package com.biddutpao.biddutpao.service;

import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.exception.ResourceNotFoundException;
import com.biddutpao.biddutpao.repository.ProsumerRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProsumerService {

    private final ProsumerRepository prosumerRepository;

    public ProsumerService(ProsumerRepository prosumerRepository) {
        this.prosumerRepository = prosumerRepository;
    }

    @Transactional(readOnly = true)
    public Prosumer getProsumer(Long id) {
        return prosumerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prosumer not found: " + id));
    }

    @Transactional(readOnly = true)
    public Prosumer getProsumerByNodeId(String nodeId) {
        return prosumerRepository.findByNodeId(nodeId)
                .orElseThrow(() -> new ResourceNotFoundException("Prosumer not found for node: " + nodeId));
    }

    @Transactional
    public Prosumer updateSurplus(Long prosumerId, BigDecimal surplusKwh) {
        Prosumer prosumer = getProsumer(prosumerId);
        prosumer.setCurrentSurplusKwh(surplusKwh);
        return prosumerRepository.save(prosumer);
    }

    @Transactional(readOnly = true)
    public Long getDefaultProsumerId() {
        return prosumerRepository.findFirstByOrderByIdAsc()
                .map(Prosumer::getId)
                .orElse(1L);
    }
}
