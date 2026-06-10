package com.aurevita.api.modules.distributor.entity;

import com.aurevita.api.common.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "distributors")
@SQLRestriction("deleted = 0")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Distributor extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long idUser;
    private Long idDirector;
    private Long idBranch;

    @Column(nullable = false)
    private String name;

    private String cpf;
    private String cnpj;
    private String phone;
    private String email;
    private String region;
}
