package dev.vitor.task_manager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record TarefaRequestDTO(
        @NotBlank
        @Size(max = 150)
        String title,
        @Size(max = 500)
        String description,
        LocalDate dueDate
) {
}
