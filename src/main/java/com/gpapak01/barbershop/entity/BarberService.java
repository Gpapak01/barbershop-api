package com.gpapak01.barbershop.entity;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity
@Table(name = "services")
public class BarberService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Boolean active;

    public BarberService() {
    }

    public BarberService(String name, String description, BigDecimal price, Boolean active) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.active = active;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public Boolean getActive() { return active; }

    // Accepting an ID here lets the request validator reject client-supplied IDs.
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setActive(Boolean active) { this.active = active; }
}
