/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.metodosagiles.licencias_conducir.exception.NoCumpleParaLicenciaException;
import com.metodosagiles.licencias_conducir.model.Licencia;
import com.metodosagiles.licencias_conducir.model.LicenciaPrecio;
import com.metodosagiles.licencias_conducir.model.Titular;
import com.metodosagiles.licencias_conducir.repository.LicenciaPrecioRepository;
import com.metodosagiles.licencias_conducir.repository.LicenciaRepository;

import lombok.AllArgsConstructor;

/**
 *
 * @author mateo
 */
@Service
@AllArgsConstructor
public class LicenciaServiceImpl implements LicenciaService{
    private final LicenciaRepository repoLicencia;
    private final LicenciaPrecioRepository repoLicenciaPrecio;


    @Override
    public boolean validarLicencia(Licencia lic){
        int edad;
        edad = Period.between(lic.getTitular().getFechaNacimiento(), LocalDate.now()).getYears();
        if(lic.getCategoria().isEmpty()){
            throw new NoCumpleParaLicenciaException("La licencia debe tener al menos una categoría");
        }
        if((lic.getCategoria().contains("A") || lic.getCategoria().contains("B")) && 
        (lic.getCategoria().contains("C") || lic.getCategoria().contains("D") || lic.getCategoria().contains("E"))){
            throw new NoCumpleParaLicenciaException("Una licencia no puede tener categorías de clase 'A' o 'B' junto con categorías de clase 'C', 'D' o 'E'");
        }
        for (int i = 0; i < lic.getCategoria().size(); i++) {
            switch(lic.getCategoria().get(i)){
                case "A" -> {
                    if (edad<17){
                        throw new NoCumpleParaLicenciaException("Edad minima para licencia 'A' es 17 años. El titular tiene " + edad + " años");
                    }break;
                }
                case "B" -> {
                    if (edad<17){
                        throw new NoCumpleParaLicenciaException("Edad minima para licencia 'B' es 17 años. El titular tiene " + edad + " años");
                    }break;
                }
                case "C" -> {
                    if(edad<21){
                        throw new NoCumpleParaLicenciaException("Edad minima para licencia 'C' es 21 años. El titular tiene " + edad + " años");
                    }else if (edad>65){
                        throw new NoCumpleParaLicenciaException("Edad maxima para licencia 'C' es 65 años. El titular tiene " + edad + " años");
                    }
                    LocalDate fechaLimite = LocalDate.now().minusYears(1);
                    if(!repoLicencia.tieneExperienciaConLicenciaB(lic.getTitular().getId(), fechaLimite)){
                        throw new NoCumpleParaLicenciaException("El titular necesita un año de experiencia en clase 'B'");
                    }break;
                }
                case "D" -> {
                    if(edad<21){
                        throw new NoCumpleParaLicenciaException("Edad minima para licencia 'D' es 21 años. El titular tiene " + edad + " años");
                    }else if (edad>65){
                        throw new NoCumpleParaLicenciaException("Edad maxima para licencia 'D' es 65 años. El titular tiene " + edad + " años");
                    }
                    LocalDate fechaLimite = LocalDate.now().minusYears(1);
                    if(!repoLicencia.tieneExperienciaConLicenciaB(lic.getTitular().getId(), fechaLimite)){
                        throw new NoCumpleParaLicenciaException("El titular necesita un año de experiencia en clase 'B'");
                    }break;
                }
                case "E" -> {
                    if(edad<21){
                        throw new NoCumpleParaLicenciaException("Edad minima para licencia 'D' es 21 años. El titular tiene " + edad + " años");
                    }else if (edad>65){
                        throw new NoCumpleParaLicenciaException("Edad maxima para licencia 'D' es 65 años. El titular tiene " + edad + " años");
                    }
                    LocalDate fechaLimite = LocalDate.now().minusYears(1);
                    if(!repoLicencia.tieneExperienciaConLicenciaB(lic.getTitular().getId(), fechaLimite)){
                        throw new NoCumpleParaLicenciaException("El titular necesita un año de experiencia en clase 'B'");
                    }break;
                }
                default -> {
                    return false;
                }
            }
        }
        return true;
    }   
    
    @Override
    public long calcularVigencia(Licencia licencia, boolean esPrimeraVez){
        int edad = Period.between(licencia.getTitular().getFechaNacimiento(), LocalDate.now()).getYears();
        if(edad<21){
            if(esPrimeraVez){
                return 1;
            }else{
                return 3;
            }
        }else if(edad<47){
            return 5;
        }else if(edad<61){
            return 4;
        }else if(edad<71){
            return 3;
        }else{
            return 1;
        }
    }
    
    @Override
    public void guardarLicencia(Licencia licencia){
        repoLicencia.save(licencia);
    }

    @Override
    public boolean esPrimeraLicencia(Titular titular){
        if (titular.getFechaNacimiento().isAfter(LocalDate.now())){
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura");
        }
        return repoLicencia.findByTitularId(titular.getId()).isEmpty();
    }

    @Override
    public List<Float> calcularCosto(Licencia lic, int vigencia) {
        List<Float> precios = new ArrayList<>();
        float sumaPrecios = 0.0f;

        // Se recorre la lista de categorías de la licencia
        for (String categoria : lic.getCategoria()) {
            
            // Se busca el precio en la base de datos
            LicenciaPrecio licenciaPrecio = repoLicenciaPrecio.findByClaseAndVigenciaAnios(categoria, vigencia)
                    .orElseThrow(() -> new RuntimeException("Precio no encontrado para la categoría: " + categoria));

            float precioBase = licenciaPrecio.getPrecio().floatValue();
            
            // Se agrega el precio individual a la lista y se le suma al total
            precios.add(precioBase); 
            sumaPrecios += precioBase;
        }

        // Se agrega la suma de todos los resultados
        precios.add(sumaPrecios);

        // Se añade la suma total más los $8.0
        precios.add(sumaPrecios + 8.0f);

        return precios;
    }

    @Override
    public List<String> obtenerCategoriasHabilitadas(Licencia licenciaAux){
        List<String> categoriasHabilitadas = new ArrayList<>();
        int edad;
        edad = Period.between(licenciaAux.getTitular().getFechaNacimiento(), LocalDate.now()).getYears();
        
        if (edad>=17){
            categoriasHabilitadas.add("A");
            categoriasHabilitadas.add("B");
        }
        if (edad>=21 && edad<=65){
            if(repoLicencia.tieneExperienciaConLicenciaB(licenciaAux.getTitular().getId(), LocalDate.now().minusYears(1))){
                categoriasHabilitadas.add("C");
                categoriasHabilitadas.add("D");
                categoriasHabilitadas.add("E");
            }
        }
        return categoriasHabilitadas;
    }
}