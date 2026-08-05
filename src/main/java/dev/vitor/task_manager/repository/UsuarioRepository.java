package dev.vitor.task_manager.repository;

import dev.vitor.task_manager.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    public Usuario findByEmail(String email);
    public boolean existsByEmail(String email);
}
