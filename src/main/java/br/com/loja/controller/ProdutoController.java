package br.com.loja.controller;

import br.com.loja.dto.ProdutoDto;
import br.com.loja.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/produtos")
@Tag(name = "Produtos")
@SecurityRequirement(name = "bearerAuth")
public class ProdutoController {
    private final ProdutoService produtos;

    public ProdutoController(ProdutoService produtos) {
        this.produtos = produtos;
    }

    @PostMapping
    @Operation(summary = "Cadastrar produto (ADMIN)")
    public ResponseEntity<ProdutoDto.Response> criar(@Valid @RequestBody ProdutoDto.Request request) {
        var produto = produtos.criar(request);
        var local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(produto.id()).toUri();
        return ResponseEntity.created(local).body(produto);
    }

    @GetMapping
    @Operation(summary = "Listar produtos com filtros opcionais e combináveis por nome e cor")
    public List<ProdutoDto.Response> listar(@RequestParam(defaultValue = "") String nome,
                                           @RequestParam(defaultValue = "") String cor) {
        return produtos.listar(nome, cor);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar um produto")
    public ProdutoDto.Response buscar(@PathVariable Long id) {
        return produtos.buscar(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar produto (ADMIN)")
    public ProdutoDto.Response atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoDto.Request request) {
        return produtos.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir produto (ADMIN)")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        produtos.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
