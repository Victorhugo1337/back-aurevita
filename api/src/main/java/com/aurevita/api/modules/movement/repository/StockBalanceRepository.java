package com.aurevita.api.modules.movement.repository;

import com.aurevita.api.modules.movement.entity.StockBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StockBalanceRepository extends JpaRepository<StockBalance, Long> {

    Optional<StockBalance> findByIdProduct(Long idProduct);
}
