package com.biddutpao.repository;

import com.biddutpao.domain.entity.Trade;
import com.biddutpao.domain.enums.TradeStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TradeRepository extends JpaRepository<Trade, Long> {

    Optional<Trade> findByTradeCode(String tradeCode);

    List<Trade> findByBuyerIdOrSellerIdOrderByCreatedAtDesc(Long buyerId, Long sellerId);

    List<Trade> findByStatusOrderByCreatedAtDesc(TradeStatus status);

    List<Trade> findByStatusInOrderByCreatedAtDesc(java.util.List<TradeStatus> statuses);
}
