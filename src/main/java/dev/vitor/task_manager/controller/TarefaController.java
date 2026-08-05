package dev.vitor.task_manager.controller;

import dev.vitor.task_manager.dto.TarefaRequestDTO;
import dev.vitor.task_manager.dto.TarefaResponseDTO;
import dev.vitor.task_manager.model.Usuario;
import dev.vitor.task_manager.service.app.TarefaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/tarefas")
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {

        this.tarefaService = tarefaService;

    }

    @PostMapping
    public ResponseEntity<TarefaResponseDTO> abrir(@Valid @RequestBody TarefaRequestDTO dto, @AuthenticationPrincipal Usuario usuario){
        TarefaResponseDTO tarefa = this.tarefaService.abrirTarefa(dto, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefa);
    }

    @GetMapping
    public ResponseEntity<List<TarefaResponseDTO>> listar(@AuthenticationPrincipal Usuario usuario){
        return ResponseEntity.ok(this.tarefaService.listarTarefas(usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TarefaResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody TarefaRequestDTO dto, @AuthenticationPrincipal Usuario usuario){
        return ResponseEntity.ok(this.tarefaService.atualizarTarefa(dto, usuario, id));
    }

    @PatchMapping("/{id}/concluir")
    public ResponseEntity<TarefaResponseDTO> concluir(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario){
        return ResponseEntity.ok(this.tarefaService.concluirTarefa(id, usuario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario){
        this.tarefaService.deletarTarefa(usuario, id);
        return ResponseEntity.noContent().build();
    }
}
