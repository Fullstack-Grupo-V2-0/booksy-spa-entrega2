package com.example.msusuarios.dto;

// Expresiones compartidas por los DTO de registro y recuperación.
// Deben coincidir con las del frontend (src/datos/validaciones.js).
public final class ReglasValidacion {

    private ReglasValidacion() {}

    // usuario@dominio.ext — sin puntos al inicio/fin ni dobles, extensión de 2+ letras
    public static final String EMAIL =
            "^[A-Za-z0-9_%+-]+(?:\\.[A-Za-z0-9_%+-]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$";
    public static final String EMAIL_MENSAJE = "El email no tiene un formato válido (ej. nombre@dominio.cl)";

    // Mínimo 8 caracteres, una mayúscula, un número y un carácter especial
    public static final String PASSWORD = "^(?=.*\\p{Lu})(?=.*\\d)(?=.*[^\\p{L}\\p{N}\\s]).{8,}$";
    public static final String PASSWORD_MENSAJE =
            "La contraseña debe tener al menos 8 caracteres, una mayúscula, un número y un carácter especial";
}
