package com.mahitha.ecom.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

    @Id
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Double price;

    @Column(name = "logo_url")
    private String logoUrl;

    protected Product() {
    }

    public Product(Long id, String name, String description, Double price, String logoUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.logoUrl = logoUrl;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Double getPrice() {
        return price;
    }

    public String getLogoUrl() {
        return logoUrl;
    }
}
