package com.info.moodtrack.repository.usuario.entradadiaria;

import com.info.moodtrack.model.EntradaDiaria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EntradaDiariaRepository extends JpaRepository<EntradaDiaria, Long> {

    Long countByUsuarioId(UUID usuarioId);

    Optional<EntradaDiaria> findTopByUsuarioIdOrderByFechaDesc(UUID usuarioId);
}