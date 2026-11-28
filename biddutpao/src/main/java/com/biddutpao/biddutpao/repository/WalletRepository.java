package com.biddutpao.biddutpao.repository;

import com.biddutpao.biddutpao.domain.Wallet;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByProsumerId(Long prosumerId);
}
