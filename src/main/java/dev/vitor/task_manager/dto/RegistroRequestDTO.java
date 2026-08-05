package dev.vitor.task_manager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequestDTO(
        @NotBlank(message = "O nome é obrigatório")
        String name,
        @NotBlank(message = "O E-mail é obrigatório")
        @Email
        String email,
        @NotBlank(message = "A senha é obrigatória!")
        @Size(min = 6, max = 100)
        String senha
) {
}
