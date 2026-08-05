package dev.vitor.task_manager.repository;

import dev.vitor.task_manager.model.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
    public List<Tarefa> findByUserId(UUID userId);
    public Optional<Tarefa> findByIdAndUserId(Long id, UUID userId);
}
