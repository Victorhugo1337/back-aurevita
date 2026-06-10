package com.aurevita.api.modules.user.entity;

import com.aurevita.api.common.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "[users]")
@SQLRestriction("deleted = 0")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    /** ADMIN | SENIOR | DIRECTOR | DISTRIBUTOR | REPRESENTANT */
    @Column(nullable = false)
    private String type;

    private Long idSeniorDirector;
    private Long idDirector;
    private Long idDistributor;
    private Long idRepresentant;
}
