package com.biddutpao.biddutpao.web.api;

import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.security.SecurityUtils;
import com.biddutpao.biddutpao.service.ProsumerService;
import java.math.BigDecimal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prosumers")
public class ProsumerApiController {

    private final ProsumerService prosumerService;

    public ProsumerApiController(ProsumerService prosumerService) {
        this.prosumerService = prosumerService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Prosumer> getProsumer(@PathVariable Long id) {
        return ResponseEntity.ok(prosumerService.getProsumer(id));
    }

    @GetMapping("/by-node/{nodeId}")
    public ResponseEntity<Prosumer> getProsumerByNode(@PathVariable String nodeId) {
        return ResponseEntity.ok(prosumerService.getProsumerByNodeId(nodeId));
    }

    @PostMapping("/{id}/surplus")
    public ResponseEntity<Prosumer> updateSurplus(
            @PathVariable Long id,
            @RequestParam BigDecimal surplusKwh) {
        return ResponseEntity.ok(prosumerService.updateSurplus(SecurityUtils.resolveProsumerId(id), surplusKwh));
    }
}
