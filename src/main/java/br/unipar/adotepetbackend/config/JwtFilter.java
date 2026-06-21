package br.unipar.adotepetbackend.config;

import br.unipar.adotepetbackend.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        try {
            String header = request.getHeader("Authorization");

            if (header != null && header.startsWith("Bearer ")) {
                String token = header.substring(7);

                if (jwtUtil.tokenValido(token)) {
                    String email = jwtUtil.extrairEmail(token);

                    usuarioRepository.findByEmail(email).ifPresent(usuario -> {
                        var auth = new UsernamePasswordAuthenticationToken(
                                usuario, null, List.of()
                        );
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("JwtFilter error: " + e.getClass().getName() + " - " + e.getMessage());
            SecurityContextHolder.clearContext();
        }

        chain.doFilter(request, response);
    }
}