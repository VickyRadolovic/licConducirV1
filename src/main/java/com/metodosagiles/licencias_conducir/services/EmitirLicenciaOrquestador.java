/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

import org.springframework.stereotype.Service;

import com.metodosagiles.licencias_conducir.dto.LicenciaRequest;
import com.metodosagiles.licencias_conducir.model.Licencia;
import com.metodosagiles.licencias_conducir.model.Titular;

import lombok.AllArgsConstructor;

/**
 *
 * @author mateo
 */
@Service
@AllArgsConstructor
public class EmitirLicenciaOrquestador {
    private final LicenciaServiceImpl licenciaService;
    private final TitularServiceImpl titularService;
    
    public Licencia emitirLicencia(LicenciaRequest datosLicencia){
        Titular titular = titularService.findByTipoDocumentoAndNumeroDocumento(datosLicencia.getTipoDocumento(), datosLicencia.getNumeroDocumento());
        //Crear licencia y cargar datos
        Licencia lic = new Licencia();
        lic.setTitular(titular);
        lic.setCategoria(datosLicencia.getCategoria());
        lic.setFechaEmision(LocalDate.now());
        //Calcular vigencia
        boolean esPrimeraVez = licenciaService.esPrimeraLicencia(titular);
        long vigencia = licenciaService.calcularVigencia(lic, esPrimeraVez);
        LocalDate fechaVencimiento;
        int edad = Period.between(titular.getFechaNacimiento(), LocalDate.now()).getYears();
        //Se calcula la fecha de vencimiento para que coincida con el cumpleaños del titular segun la vigencia
        fechaVencimiento = titular.getFechaNacimiento().plusYears(vigencia+edad);
        lic.setFechaVencimiento(fechaVencimiento);
        //Asignar estado y fecha de transacción
        lic.setEstado("Activa");
        lic.setTransactionDate(LocalDateTime.now());
        lic.setAdminUser(datosLicencia.getAdminUser());
        lic.setObservaciones(datosLicencia.getObservaciones());
        
        licenciaService.validarLicencia(lic);
        licenciaService.guardarLicencia(lic);
        return lic;
    }
    
}