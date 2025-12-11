package com.info.moodtrack.service.usuario;

import com.info.moodtrack.dto.usuario.UsuarioCreateDto;
import com.info.moodtrack.dto.usuario.UsuarioDto;
import com.info.moodtrack.dto.usuario.UsuarioResumenDto;
import com.info.moodtrack.exception.ResourceNotFoundException;
import com.info.moodtrack.mapper.perfil.PerfilMapper;
import com.info.moodtrack.mapper.usuario.ResumenUsuarioMapper;
import com.info.moodtrack.mapper.usuario.UsuarioMapper;
import com.info.moodtrack.model.EntradaDiaria;
import com.info.moodtrack.model.PerfilUsuario;
import com.info.moodtrack.model.Usuario;
import com.info.moodtrack.repository.usuario.UsuarioRepository;
import com.info.moodtrack.repository.usuario.entradadiaria.EntradaDiariaRepository;
import com.info.moodtrack.repository.usuario.specification.UsuarioSpecifications;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EntradaDiariaRepository entradaDiariaRepository;
    private final ResumenUsuarioMapper resumenUsuarioMapper;

    @Override
    public List<UsuarioDto> obtenerTodos(String nombre, String email, String colorFavorito) {

        Specification<Usuario> spec = Specification.unrestricted();

        if (nombre != null && !nombre.isBlank()) {
            spec = spec.and(UsuarioSpecifications.nombre(nombre));
        }
        if (email != null && !email.isBlank()) {
            spec = spec.and(UsuarioSpecifications.email(email));
        }
        if (colorFavorito != null && !colorFavorito.isBlank()) {
            spec = spec.and(UsuarioSpecifications.colorFavorito(colorFavorito));
        }

        List<Usuario> usuarioList = usuarioRepository.findAll(spec);

        return UsuarioMapper.toDtoList(usuarioList);
    }

    @Override
    public Optional<UsuarioDto> obtenerPorId(UUID id) {
        Optional<Usuario> usuario = usuarioRepository.findById(id);
        if (usuario.isPresent()) {
            Usuario usuarioEntity = usuario.get();
            return Optional.of(UsuarioMapper.toDto(usuarioEntity));
        }
        return Optional.empty();
    }

    @Override
    public UsuarioDto crearUsuario(UsuarioCreateDto usuarioCreateDto) {
        Usuario usuario = UsuarioMapper.toEntity(usuarioCreateDto);
        usuario = usuarioRepository.save(usuario);
        return UsuarioMapper.toDto(usuario);
    }

    @Override
    public UsuarioDto updateUsuario(UUID id, UsuarioCreateDto usuarioCreateDto) {
        Optional<Usuario> usuario = usuarioRepository.findById(id);

        if (usuario.isPresent()) {
            Optional<Usuario> usuarioExist = usuarioRepository.findByEmail(usuarioCreateDto.getEmail());

            if (usuarioExist.isPresent() && !usuarioExist.get().getId().equals(id)) {
                throw new IllegalArgumentException("Mail no disponible");
            }

            Usuario usuarioEntity = usuario.get();
            usuarioEntity.setNombre(usuarioCreateDto.getNombre());
            usuarioEntity.setEmail(usuarioCreateDto.getEmail());

            PerfilUsuario perfilUsuario = usuarioEntity.getPerfil();
            if (perfilUsuario == null) {
                perfilUsuario = PerfilMapper.toEntity(usuarioCreateDto.getPerfilUsuarioDto());
                usuarioEntity.setPerfil(perfilUsuario);
            } else {
                perfilUsuario.setBio(usuarioCreateDto.getPerfilUsuarioDto().getBio());
                perfilUsuario.setColorFavorito(usuarioCreateDto.getPerfilUsuarioDto().getColorFavorito());
                perfilUsuario.setFraseDelDia(usuarioCreateDto.getPerfilUsuarioDto().getFraseDelDia());
            }

            Usuario usuarioActualizado = usuarioRepository.save(usuarioEntity);
            log.info("Usuario actualizado con id {}", usuarioActualizado.getId());

            return UsuarioMapper.toDto(usuarioActualizado);
        }
        return null;
    }

    @Override
    public boolean eliminarUsuario(UUID id) {
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public UsuarioResumenDto obtenerResumenUsuario(UUID usuarioId) {

        log.info("Construyendo resumen para el usuario con id: {}", usuarioId);

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", usuarioId));

        Long cantidadEntradas = entradaDiariaRepository.countByUsuarioId(usuarioId);

        LocalDate fechaUltimaEntrada = null;
        Optional<EntradaDiaria> ultimaEntrada = entradaDiariaRepository
                .findTopByUsuarioIdOrderByFechaDesc(usuarioId);

        if (ultimaEntrada.isPresent()) {
            fechaUltimaEntrada = ultimaEntrada.get().getFecha();
        }

        log.info("Resumen construido: usuario={}, entradas={}", usuario.getNombre(), cantidadEntradas);

        return resumenUsuarioMapper.toResumenDto(usuario, cantidadEntradas, fechaUltimaEntrada);
    }
}