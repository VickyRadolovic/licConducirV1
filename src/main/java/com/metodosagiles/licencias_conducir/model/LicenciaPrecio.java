package com.metodosagiles.licencias_conducir.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "licencias_precios")
public class LicenciaPrecio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1)
    private String clase; // A, B, C, D, E, G

    @Column(nullable = false)
    private Integer vigenciaAnios; // 5, 4, 3, 1

    @Column(nullable = false)
    private Double precio; // El costo en $

    // Constructores
    public LicenciaPrecio() {}

    public LicenciaPrecio(String clase, Integer vigenciaAnios, Double precio) {
        this.clase = clase;
        this.vigenciaAnios = vigenciaAnios;
        this.precio = precio;
    }
}
