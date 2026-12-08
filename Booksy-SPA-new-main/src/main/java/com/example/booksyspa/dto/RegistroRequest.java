package com.example.booksyspa.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Las validaciones las hace ms-usuarios; Booksy solo reenvía los datos.
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistroRequest {
    private String nombre;
    private String email;
    private String password;
    private String confirmarPassword;
}
