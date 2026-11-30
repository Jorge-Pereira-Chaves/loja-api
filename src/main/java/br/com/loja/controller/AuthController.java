package br.com.loja.controller;

import br.com.loja.dto.LoginDto;
import br.com.loja.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    @Operation(summary = "Fazer login e obter token JWT")
    public LoginDto.Response login(@Valid @RequestBody LoginDto.Request request) {
        return auth.login(request);
    }
}
