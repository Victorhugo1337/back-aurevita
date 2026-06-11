package com.aurevita.api.modules.representant.repository;

import com.aurevita.api.modules.representant.entity.Representant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepresentantRepository extends JpaRepository<Representant, Long> {

    List<Representant> findByIdDistributor(Long idDistributor);

    long countByIdDistributor(Long idDistributor);
}
