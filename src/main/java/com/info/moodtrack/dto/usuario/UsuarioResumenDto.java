package com.info.moodtrack.dto.usuario;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResumenDto {

    private String nombre;
    private String email;
    private String colorFavorito;
    private Long cantidadEntradas;
    private LocalDate fechaUltimaEntrada;
}