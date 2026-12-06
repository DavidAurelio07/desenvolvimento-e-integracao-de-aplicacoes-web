package com.example.sistema_matriculas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.example.sistema_matriculas.model.Aluno;
import com.example.sistema_matriculas.model.Usuario;
import com.example.sistema_matriculas.repository.UsuarioRepository;
import com.example.sistema_matriculas.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceTest {

    @Mock UsuarioRepository usuarioRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;

    @InjectMocks AutenticacaoService service;

    private Usuario usuario(String login, String hash) {
        Aluno a = new Aluno();
        a.setLogin(login);
        a.setNome("Aluno Teste");
        a.setSenhaHash(hash);
        return a;
    }

    @Test
    void loginComSucessoRetornaToken() {
        Usuario u = usuario("aluno1", "hash");
        when(usuarioRepository.findByLogin("aluno1")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("123456", "hash")).thenReturn(true);
        when(jwtService.gerarToken("aluno1", "ALUNO")).thenReturn("token-xyz");

        AutenticacaoService.ResultadoLogin r = service.login("aluno1", "123456");

        assertEquals("token-xyz", r.token());
        assertEquals("ALUNO", r.papel());
        assertEquals("aluno1", r.login());
    }

    @Test
    void loginComSenhaErradaLancaExcecao() {
        Usuario u = usuario("aluno1", "hash");
        when(usuarioRepository.findByLogin("aluno1")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("errada", "hash")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> service.login("aluno1", "errada"));
    }

    @Test
    void loginComUsuarioInexistenteLancaExcecao() {
        when(usuarioRepository.findByLogin("naoexiste")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class, () -> service.login("naoexiste", "123456"));
    }
}
