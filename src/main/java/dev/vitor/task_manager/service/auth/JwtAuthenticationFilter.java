package dev.vitor.task_manager.service.auth;

import dev.vitor.task_manager.model.Usuario;
import dev.vitor.task_manager.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;


@Component
// Filtro de segurança utilizado em cada requisição
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public JwtAuthenticationFilter(TokenService tokenService, UsuarioRepository usuarioRepository) {
        this.tokenService = tokenService;
        this.usuarioRepository = usuarioRepository;
    }

    // Método utilizado para extrair o token enviado na request
    private String recuperarToken(HttpServletRequest request){
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")){
            return null;
        }
        return header.replace("Bearer ", "");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse
            response, FilterChain filterChain) throws ServletException, IOException {
        String token = recuperarToken(request);
        if(token != null){
            String email = this.tokenService.validarToken(token);
            if(email != null){
                Usuario usuario = this.usuarioRepository.findByEmail(email);
                if(usuario != null){
                    var autenticacao = new UsernamePasswordAuthenticationToken(usuario,
                            null, usuario.getAuthorities());
                    // Settando quem está autenticado para o resto da request
                    SecurityContextHolder.getContext().setAuthentication(autenticacao);
                }
            }
        }
        filterChain.doFilter(request,response);
    }
}
