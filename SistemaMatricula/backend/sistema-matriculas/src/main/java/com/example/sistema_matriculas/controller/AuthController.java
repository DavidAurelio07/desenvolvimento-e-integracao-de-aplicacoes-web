package com.example.sistema_matriculas.controller;

import com.example.sistema_matriculas.dto.LoginRequest;
import com.example.sistema_matriculas.dto.LoginResponse;
import com.example.sistema_matriculas.service.AutenticacaoService;
import com.example.sistema_matriculas.service.AutenticacaoService.ResultadoLogin;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AutenticacaoService autenticacaoService;

    public AuthController(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        ResultadoLogin r = autenticacaoService.login(request.login(), request.senha());
        return ResponseEntity.ok(new LoginResponse(r.token(), r.nome(), r.login(), r.papel()));
    }
}
