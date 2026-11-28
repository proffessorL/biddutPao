package com.biddutpao.biddutpao.web.api;

import com.biddutpao.biddutpao.domain.LedgerEntry;
import com.biddutpao.biddutpao.domain.Wallet;
import com.biddutpao.biddutpao.security.SecurityUtils;
import com.biddutpao.biddutpao.service.WalletService;
import com.biddutpao.biddutpao.web.dto.TopupRequest;
import com.biddutpao.biddutpao.web.dto.WithdrawRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallet")
public class WalletApiController {

    private final WalletService walletService;

    public WalletApiController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/topup")
    public ResponseEntity<Wallet> topUp(
            @RequestParam(required = false) Long prosumerId,
            @Valid @RequestBody TopupRequest request) {
        Wallet wallet = walletService.topUp(SecurityUtils.resolveProsumerId(prosumerId),
                request.amount(), request.paymentRail());
        return ResponseEntity.ok(wallet);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Wallet> withdraw(
            @RequestParam(required = false) Long prosumerId,
            @Valid @RequestBody WithdrawRequest request) {
        Wallet wallet = walletService.withdraw(SecurityUtils.resolveProsumerId(prosumerId), request.amount());
        return ResponseEntity.ok(wallet);
    }

    @GetMapping("/ledger")
    public ResponseEntity<List<LedgerEntry>> getLedger(@RequestParam(required = false) Long prosumerId) {
        Wallet wallet = walletService.getWallet(SecurityUtils.resolveProsumerId(prosumerId));
        return ResponseEntity.ok(walletService.getLedger(wallet.getId()));
    }
}
