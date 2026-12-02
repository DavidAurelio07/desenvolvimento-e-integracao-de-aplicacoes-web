package com.example.sistema_matriculas.service;

import com.example.sistema_matriculas.model.Usuario;
import com.example.sistema_matriculas.repository.UsuarioRepository;
import com.example.sistema_matriculas.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Autenticacao por login e senha. Valida a senha com BCrypt e emite um
 * token JWT. Atende ao requisito de login obrigatorio para todos os perfis.
 */
@Service
public class AutenticacaoService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AutenticacaoService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public record ResultadoLogin(String token, String nome, String login, String papel) {}

    public ResultadoLogin login(String login, String senha) {
        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new BadCredentialsException("Login ou senha invalidos"));

        if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
            throw new BadCredentialsException("Login ou senha invalidos");
        }

        String token = jwtService.gerarToken(usuario.getLogin(), usuario.getPapel());
        return new ResultadoLogin(token, usuario.getNome(), usuario.getLogin(), usuario.getPapel());
    }
}
