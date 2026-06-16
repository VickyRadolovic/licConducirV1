/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.metodosagiles.licencias_conducir.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LicenciaRequest {
    private String nombre;
    private String apellido;
    private String numeroDocumento;
    private String tipoDocumento;
    private List<String> categoria;
    private List<String> observaciones;
    private String adminUser;
    
    public LicenciaRequest(){
    }   
    
}
