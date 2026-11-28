package com.biddutpao.biddutpao.web.api;

import com.biddutpao.biddutpao.domain.Trade;
import com.biddutpao.biddutpao.domain.TradeStatus;
import com.biddutpao.biddutpao.security.SecurityUtils;
import com.biddutpao.biddutpao.service.TradeService;
import com.biddutpao.biddutpao.web.dto.PurchaseRequest;
import com.biddutpao.biddutpao.web.dto.RefundRequest;
import com.biddutpao.biddutpao.web.dto.TradeReceiptDto;
import jakarta.validation.Valid;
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
@RequestMapping("/api/trades")
public class TradeApiController {

    private final TradeService tradeService;

    public TradeApiController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @PostMapping("/buy")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Trade> buy(
            @RequestParam(required = false) Long buyerId,
            @Valid @RequestBody PurchaseRequest request) {
        Trade trade = tradeService.executePurchase(SecurityUtils.resolveProsumerId(buyerId),
                request.listingId(), request.requestedKwh());
        return ResponseEntity.status(HttpStatus.CREATED).body(trade);
    }

    @GetMapping("/active")
    public ResponseEntity<List<Trade>> getActiveTrades() {
        List<Trade> active = tradeService.getActiveTrades();
        return ResponseEntity.ok(active);
    }

    @GetMapping("/receipts")
    public ResponseEntity<List<TradeReceiptDto>> getReceipts(@RequestParam(required = false) Long prosumerId) {
        return ResponseEntity.ok(tradeService.getSettlementReceipts(SecurityUtils.resolveProsumerId(prosumerId)));
    }

    @GetMapping("/{id}/receipt")
    public ResponseEntity<TradeReceiptDto> getReceipt(@PathVariable String id) {
        TradeReceiptDto receipt;
        try {
            receipt = tradeService.getTradeReceipt(Long.parseLong(id));
        } catch (NumberFormatException ex) {
            receipt = tradeService.getTradeReceiptByCode(id);
        }
        return ResponseEntity.ok(receipt);
    }

    @PostMapping("/{id}/settle")
    public ResponseEntity<Trade> settle(@PathVariable Long id) {
        return ResponseEntity.ok(tradeService.settleTrade(id));
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<Trade> refund(@PathVariable Long id, @Valid @RequestBody RefundRequest request) {
        return ResponseEntity.ok(tradeService.refundTrade(id, request.amount()));
    }
}
