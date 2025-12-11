package com.info.moodtrack.mapper.usuario;

import com.info.moodtrack.dto.usuario.UsuarioResumenDto;
import com.info.moodtrack.model.Usuario;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ResumenUsuarioMapper {

    public UsuarioResumenDto toResumenDto(Usuario usuario,
            Long cantidadEntradas,
            LocalDate fechaUltimaEntrada) {

        String colorFavorito = null;
        if (usuario.getPerfil() != null) {
            colorFavorito = usuario.getPerfil().getColorFavorito();
        }

        return UsuarioResumenDto.builder()
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .colorFavorito(colorFavorito)
                .cantidadEntradas(cantidadEntradas)
                .fechaUltimaEntrada(fechaUltimaEntrada)
                .build();
    }
}