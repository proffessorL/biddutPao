package com.biddutpao.service;

import com.biddutpao.domain.entity.Prosumer;
import com.biddutpao.domain.enums.UserRole;
import com.biddutpao.domain.entity.Wallet;
import com.biddutpao.repository.ProsumerRepository;
import com.biddutpao.repository.WalletRepository;
import com.biddutpao.dto.RegisterRequest;
import java.math.BigDecimal;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final ProsumerRepository prosumerRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(ProsumerRepository prosumerRepository, WalletRepository walletRepository,
            PasswordEncoder passwordEncoder) {
        this.prosumerRepository = prosumerRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Prosumer register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (prosumerRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }
        UserRole role = request.getRole() == null ? UserRole.CONSUMER : request.getRole();
        if (role == UserRole.ADMIN) {
            throw new IllegalArgumentException("Administrator accounts are provisioned by the grid operator");
        }

        Prosumer prosumer = new Prosumer();
        prosumer.setFullName(request.getFullName().trim());
        prosumer.setEmail(email);
        prosumer.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        prosumer.setRole(role);
        prosumer.setEnabled(true);
        prosumer.setFailedAttempts(0);
        Prosumer saved = prosumerRepository.save(prosumer);

        Wallet wallet = new Wallet();
        wallet.setProsumer(saved);
        wallet.setAvailableBalance(BigDecimal.ZERO);
        wallet.setLockedEscrow(BigDecimal.ZERO);
        walletRepository.save(wallet);

        return saved;
    }
}
