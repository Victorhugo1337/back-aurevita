package com.aurevita.api.modules.distributor.repository;

import com.aurevita.api.modules.distributor.entity.Distributor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DistributorRepository extends JpaRepository<Distributor, Long> {

    List<Distributor> findByIdDirector(Long idDirector);
}
