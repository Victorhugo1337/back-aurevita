package com.aurevita.api.modules.director.entity;

import com.aurevita.api.common.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "directors")
@SQLRestriction("deleted = 0")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Director extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 20)
    private String document;

    private String phone;

    @Column(nullable = false, length = 200)
    private String address;

    @Column(nullable = false, length = 20)
    private String number;

    @Column(nullable = false, length = 120)
    private String district;

    @Column(nullable = false, length = 12)
    private String zipCode;

    @Column(nullable = false, length = 120)
    private String city;

    @Column(nullable = false, length = 2)
    private String state;

    private String complement;
    private String ie;

    @Column(nullable = false)
    private Long idSeniorDirector;

    @Builder.Default
    private Boolean automaticRepass = false;
}
