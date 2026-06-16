/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.metodosagiles.licencias_conducir.exception;

/**
 *
 * @author mateo
 */
public class NoCumpleParaLicenciaException extends RuntimeException{
    public NoCumpleParaLicenciaException(String message) {
        super(message);
    }

    public NoCumpleParaLicenciaException(String message, Throwable cause) {
        super(message, cause);
    }
}
