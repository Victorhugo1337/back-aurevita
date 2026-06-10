package com.aurevita.api.modules.director.repository;

import com.aurevita.api.modules.director.entity.Director;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DirectorRepository extends JpaRepository<Director, Long> {

    List<Director> findByIdSeniorDirector(Long idSeniorDirector);
}
