package dev.vitor.task_manager.service.app;


import dev.vitor.task_manager.dto.TarefaRequestDTO;
import dev.vitor.task_manager.dto.TarefaResponseDTO;
import dev.vitor.task_manager.exception.EntidadeNaoEncontradaException;
import dev.vitor.task_manager.model.Tarefa;
import dev.vitor.task_manager.model.Usuario;
import dev.vitor.task_manager.repository.TarefaRepository;
import dev.vitor.task_manager.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TarefaService {

    private final UsuarioRepository usuarioRepository;
    private final TarefaRepository tarefaRepository;

    @Autowired
    public TarefaService(UsuarioRepository usuarioRepository, TarefaRepository tarefaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.tarefaRepository = tarefaRepository;
    }

    private Tarefa buscarPorId(Long id, Usuario usuario){
        return this.tarefaRepository.findByIdAndUserId(id, usuario.getId())
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Tarefa não encontrada"));
    }

    private TarefaResponseDTO toTarefaDTO(Tarefa tarefa){
        return new TarefaResponseDTO(tarefa.getId(), tarefa.getTitle(), tarefa.getDescription(), tarefa.getDueDate(), tarefa.isCompleted(), tarefa.getUser().getName());
    }

    @Transactional
    public TarefaResponseDTO abrirTarefa(TarefaRequestDTO dto, Usuario usuario){
        Tarefa tarefa = new Tarefa();
        tarefa.setTitle(dto.title());
        tarefa.setDescription(dto.description());
        tarefa.setDueDate(dto.dueDate());
        tarefa.setCompleted(false);
        tarefa.setUser(usuario);

        this.tarefaRepository.save(tarefa);

        return toTarefaDTO(tarefa);
    }

    @Transactional
    public TarefaResponseDTO atualizarTarefa(TarefaRequestDTO dto, Usuario usuario, Long id){
        Tarefa tarefa = buscarPorId(id, usuario);
        tarefa.setTitle(dto.title());
        tarefa.setDescription(dto.description());
        tarefa.setDueDate(dto.dueDate());
        this.tarefaRepository.save(tarefa);

        return toTarefaDTO(tarefa);
    }

    @Transactional
    public TarefaResponseDTO concluirTarefa(Long id, Usuario usuario){
        Tarefa tarefa = buscarPorId(id, usuario);
        tarefa.setCompleted(true);
        this.tarefaRepository.save(tarefa);

        return toTarefaDTO(tarefa);
    }

    @Transactional
    public void deletarTarefa(Usuario usuario, Long id){
        Tarefa tarefa = buscarPorId(id, usuario);
        this.tarefaRepository.delete(tarefa);
    }

    public List<TarefaResponseDTO> listarTarefas(Usuario usuario){
        List<Tarefa> tarefas = this.tarefaRepository.findByUserId(usuario.getId());
        return tarefas.stream().map(this::toTarefaDTO).toList();
    }
}
