package br.com.loja.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class PedidoDto {
    private PedidoDto() {}

    @Schema(name = "PedidoItemRequest")
    public record ItemRequest(@NotNull @Positive Long produtoId, @NotNull @Positive Integer quantidade) {}
    @Schema(name = "PedidoRequest")
    public record Request(@NotEmpty @Size(max = 100) List<@NotNull @Valid ItemRequest> itens) {}
    @Schema(name = "PedidoItemResponse")
    public record ItemResponse(Long produtoId, String nomeProduto, int quantidade, BigDecimal precoUnitario) {}
    @Schema(name = "PedidoResponse")
    public record Response(Long id, String cliente, Instant criadoEm, List<ItemResponse> itens, BigDecimal total) {}
}
