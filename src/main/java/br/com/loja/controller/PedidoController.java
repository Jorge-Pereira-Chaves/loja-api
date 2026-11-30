package br.com.loja.controller;

import br.com.loja.dto.PedidoDto;
import br.com.loja.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos")
@SecurityRequirement(name = "bearerAuth")
public class PedidoController {
    private final PedidoService pedidos;

    public PedidoController(PedidoService pedidos) {
        this.pedidos = pedidos;
    }

    @PostMapping
    @ResponseStatus(CREATED)
    @Operation(summary = "Criar pedido e dar baixa no estoque")
    public PedidoDto.Response criar(Authentication usuario, @Valid @RequestBody PedidoDto.Request request) {
        return pedidos.criar(usuario.getName(), request);
    }

    @GetMapping
    @Operation(summary = "Listar pedidos próprios (COMUM) ou todos os pedidos (ADMIN)")
    public List<PedidoDto.Response> listar(Authentication usuario) {
        boolean admin = usuario.getAuthorities().stream()
                .anyMatch(autoridade -> autoridade.getAuthority().equals("ROLE_ADMIN"));
        return pedidos.listar(usuario.getName(), admin);
    }
}
