package br.com.loja.controller;

import br.com.loja.dto.CategoriaDto;
import br.com.loja.dto.ProdutoDto;
import br.com.loja.service.CategoriaService;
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
@RequestMapping("/categorias")
@Tag(name = "Categorias")
@SecurityRequirement(name = "bearerAuth")
public class CategoriaController {
    private final CategoriaService categorias;
    private final ProdutoService produtos;

    public CategoriaController(CategoriaService categorias, ProdutoService produtos) {
        this.categorias = categorias;
        this.produtos = produtos;
    }

    @PostMapping
    @Operation(summary = "Cadastrar categoria (ADMIN)")
    public ResponseEntity<CategoriaDto.Response> criar(@Valid @RequestBody CategoriaDto.Request request) {
        var categoria = categorias.criar(request);
        var local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(categoria.id()).toUri();
        return ResponseEntity.created(local).body(categoria);
    }

    @GetMapping
    @Operation(summary = "Listar categorias")
    public List<CategoriaDto.Response> listar() {
        return categorias.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar uma categoria")
    public CategoriaDto.Response buscar(@PathVariable Long id) {
        return categorias.buscar(id);
    }

    @GetMapping("/{id}/produtos")
    @Operation(summary = "Listar produtos da categoria indicada no caminho")
    public List<ProdutoDto.Response> listarProdutos(@PathVariable Long id) {
        return produtos.listarPorCategoria(id);
    }
}
