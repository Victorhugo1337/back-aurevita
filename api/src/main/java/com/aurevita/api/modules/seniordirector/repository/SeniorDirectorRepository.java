package com.aurevita.api.modules.seniordirector.repository;

import com.aurevita.api.modules.seniordirector.entity.SeniorDirector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeniorDirectorRepository extends JpaRepository<SeniorDirector, Long> {
}
