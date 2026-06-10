package com.aurevita.api.modules.order.repository;

import com.aurevita.api.modules.order.entity.VwOrderSummary;
import com.aurevita.api.modules.order.projection.OrderLeadTimeProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VwOrderSummaryRepository extends JpaRepository<VwOrderSummary, Long>,
        JpaSpecificationExecutor<VwOrderSummary> {

    @Query(value = "SELECT orderId, createdAt, idBranch, total, status, pendingAt, approvedAt, leadTimeHoras " +
                   "FROM fn_orders_by_period(:de, :ate)", nativeQuery = true)
    List<OrderLeadTimeProjection> findOrdersByPeriod(
            @Param("de") LocalDateTime de,
            @Param("ate") LocalDateTime ate);
}
