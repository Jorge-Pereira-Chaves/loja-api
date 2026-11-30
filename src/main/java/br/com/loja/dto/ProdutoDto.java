package br.com.loja.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public final class ProdutoDto {
    private ProdutoDto() {}

    @Schema(name = "ProdutoRequest")
    public record Request(
            @NotBlank @Size(max = 120) String nome,
            @NotBlank @Size(max = 40) String cor,
            @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal preco,
            @NotNull @PositiveOrZero Integer estoque,
            @NotNull @Positive Long categoriaId) {}

    @Schema(name = "ProdutoResponse")
    public record Response(
            Long id, String nome, String cor, BigDecimal preco, int estoque,
            CategoriaDto.Response categoria) {}
}
