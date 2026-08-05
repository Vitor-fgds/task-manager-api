package dev.vitor.task_manager.dto;

import java.time.LocalDate;

public record TarefaResponseDTO(
        Long id,
        String title,
        String description,
        LocalDate dueDate,
        boolean completed,
        String userName
) {
}
