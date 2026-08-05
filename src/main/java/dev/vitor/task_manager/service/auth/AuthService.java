package dev.vitor.task_manager.service.auth;

import dev.vitor.task_manager.dto.RegistroRequestDTO;
import dev.vitor.task_manager.exception.RegraDeNegocioException;
import dev.vitor.task_manager.model.Usuario;
import dev.vitor.task_manager.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registrar(RegistroRequestDTO dto){
        if(this.usuarioRepository.existsByEmail(dto.email())){
            throw new RegraDeNegocioException("Já existe um usuário cadastrado com este email!");
        }
        String senhaCriptografada = this.passwordEncoder.encode(dto.senha());

        Usuario novoUsuario = new Usuario(dto.name(), dto.email(), senhaCriptografada);

        this.usuarioRepository.save(novoUsuario);
    }
}
