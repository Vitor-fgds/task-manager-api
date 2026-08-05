package dev.vitor.task_manager.controller;

import dev.vitor.task_manager.dto.LoginRequestDTO;
import dev.vitor.task_manager.dto.RegistroRequestDTO;
import dev.vitor.task_manager.dto.TokenResponseDTO;
import dev.vitor.task_manager.model.Usuario;
import dev.vitor.task_manager.service.auth.AuthService;
import dev.vitor.task_manager.service.auth.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    @Autowired
    public AuthController(AuthService authService, AuthenticationManager authenticationManager, TokenService tokenService) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
    }

    @PostMapping("/registrar")
    public ResponseEntity<Void> registrar(@Valid @RequestBody RegistroRequestDTO dto){
        this.authService.registrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto){
        var credenciais = new UsernamePasswordAuthenticationToken(dto.email(), dto.senha());

        try{
            var autenticacao = this.authenticationManager.authenticate(credenciais);

            Usuario usuarioAutenticado = (Usuario) autenticacao.getPrincipal();
            String token = tokenService.gerarToken(usuarioAutenticado);

            return ResponseEntity.ok(new TokenResponseDTO(token));
        } catch (AuthenticationException exception){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
