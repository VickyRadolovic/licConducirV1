/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.metodosagiles.licencias_conducir.services;

import java.util.List;

import com.metodosagiles.licencias_conducir.model.Licencia;
import com.metodosagiles.licencias_conducir.model.Titular;

/**
 *
 * @author mateo
 */
public interface LicenciaService {
    public boolean validarLicencia(Licencia licencia);

    public long calcularVigencia(Licencia licencia, boolean esPrimeraVez);

    public void guardarLicencia(Licencia licencia);

    public boolean esPrimeraLicencia(Titular titular);

    public List<Float> calcularCosto(Licencia lic, int vigencia);

    public List<String> obtenerCategoriasHabilitadas(Licencia licenciaAux);
}
