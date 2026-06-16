
package com.metodosagiles.licencias_conducir.model;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 *
 * @author mateo
 */
@Entity
@Getter
@Setter
@Table(name = "licencia")
public class Licencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(optional = false)
    @JoinColumn(name = "titular_id", nullable = false)
    private Titular titular;
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "licencia_categoria", joinColumns = @JoinColumn(name = "licencia_id"))
    @Column(name = "categoria")
    private List<String> categoria;
    
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;
    private List<String> observaciones;
    private String estado;
    private String adminUser;
    private java.time.LocalDateTime transactionDate;
    
    public Licencia(){
    }
    
    public Licencia(Long id,
                    Titular titular,
                    List<String> categoria,
                    LocalDate fechaEmision,
                    LocalDate fechaVencimiento,
                    List<String> observaciones,
                    String estado,
                    String adminUser,
                    LocalDateTime transactionDate) {
        this.id = id;
        this.titular = titular;
        this.categoria = categoria;
        this.fechaEmision = fechaEmision;
        this.fechaVencimiento = fechaVencimiento;
        this.observaciones = observaciones;
        this.estado = estado;
        this.adminUser = adminUser;
        this.transactionDate = transactionDate;
    }
    
}
