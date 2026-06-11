package com.aurevita.api.modules.invoiceconfig.repository;

import com.aurevita.api.modules.invoiceconfig.entity.InvoiceConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvoiceConfigRepository extends JpaRepository<InvoiceConfig, Long> {
}
