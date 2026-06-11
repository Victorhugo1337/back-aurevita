package com.aurevita.api.modules.user.repository;

import com.aurevita.api.modules.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u WHERE u.email = :email")
    Optional<User> findByEmail(@Param("email") String email);

    Optional<User> findByEmailAndDeleted(String email, Boolean deleted);

    boolean existsByEmail(String email);

    Page<User> findByIdSeniorDirector(Long idSeniorDirector, Pageable pageable);

    Page<User> findByTypeInAndDeletedFalse(java.util.List<String> types, Pageable pageable);
}
