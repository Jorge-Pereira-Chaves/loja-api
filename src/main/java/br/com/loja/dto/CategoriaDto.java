package br.com.loja.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class CategoriaDto {
    private CategoriaDto() {}

    @Schema(name = "CategoriaRequest")
    public record Request(@NotBlank @Size(max = 100) String nome) {}
    @Schema(name = "CategoriaResponse")
    public record Response(Long id, String nome) {}
}
