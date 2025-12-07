package com.project.cardapio.security;

import com.project.cardapio.repository.UserRepository;
import com.project.cardapio.services.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    TokenService tokenService;

    @Autowired
    UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var token = this.recoverToken(request);
        log.info("Token recebido {}", token);

        if(token != null){
            var login = tokenService.validateToken(token);
            log.info("Login extraído do token: '{}'", login);

            var user = userRepository.findByLogin(login).orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + login));;
            log.info("Usuário encontrado no banco: {}", user.getUsername());

            var authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.debug("Autenticação adicionada ao SecurityContext para usuário {}", user.getUsername());

        }
        filterChain.doFilter(request, response);
    }

    private String recoverToken(HttpServletRequest request){
        var authHeader = request.getHeader("Authorization");
        if(authHeader == null) {
            log.info("Header Authorization não encontrado");
            return null;
        }

        log.info("Header Authorization completo: '{}'", authHeader);

        if(authHeader.startsWith("Bearer ")) {
            String token = authHeader.replace("Bearer ", "").trim();
            log.info("Token após remover Bearer: '{}'", token);
            return token;
        }

        log.warn("Header Authorization não começa com 'Bearer '");
        return authHeader.trim();
    }
}
