package dev.vitor.task_manager.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record UsuarioResponseDTO(
        UUID id,
        String name,
        String email,
        LocalDateTime createdAt
) {
}
