package com.aurevita.api.modules.product.entity;

import com.aurevita.api.common.audit.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "product_images")
@SQLRestriction("deleted = 0")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idProduct;

    @Column(nullable = false)
    private String objectKey;

    private String bucket;

    @Column(nullable = false)
    private String url;

    private String contentType;
    private Long size;
    private Integer position;
    private Boolean isPrimary;
}
