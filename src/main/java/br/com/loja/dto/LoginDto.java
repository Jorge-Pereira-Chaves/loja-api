package br.com.loja.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import br.com.loja.model.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class LoginDto {
    private LoginDto() {}

    @Schema(name = "LoginRequest")
    public record Request(
            @NotBlank @Email @Size(max = 120) String email,
            @NotBlank @Size(max = 72) String senha) {}

    @Schema(name = "LoginResponse")
    public record Response(String token, String tipo, long expiraEmSegundos, Perfil perfil) {}
}
