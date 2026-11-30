package br.com.loja.service;

import br.com.loja.dto.ProdutoDto;
import br.com.loja.model.Produto;
import br.com.loja.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class ProdutoService {
    private final ProdutoRepository produtos;
    private final CategoriaService categorias;

    public ProdutoService(ProdutoRepository produtos, CategoriaService categorias) {
        this.produtos = produtos;
        this.categorias = categorias;
    }

    @Transactional
    public ProdutoDto.Response criar(ProdutoDto.Request request) {
        var categoria = categorias.encontrar(request.categoriaId());
        var produto = new Produto(request.nome().strip(), request.cor().strip(),
                request.preco(), request.estoque(), categoria);
        return resposta(produtos.save(produto));
    }

    public List<ProdutoDto.Response> listar(String nome, String cor) {
        return produtos.findByNomeContainingIgnoreCaseAndCorContainingIgnoreCaseOrderById(nome.strip(), cor.strip())
                .stream().map(ProdutoService::resposta).toList();
    }

    public List<ProdutoDto.Response> listarPorCategoria(Long categoriaId) {
        categorias.encontrar(categoriaId);
        return produtos.findByCategoriaIdOrderById(categoriaId).stream().map(ProdutoService::resposta).toList();
    }

    public ProdutoDto.Response buscar(Long id) {
        return resposta(produtos.findById(id).orElseThrow(ProdutoService::naoEncontrado));
    }

    @Transactional
    public ProdutoDto.Response atualizar(Long id, ProdutoDto.Request request) {
        var produto = encontrarParaEscrita(id);
        var categoria = categorias.encontrar(request.categoriaId());
        produto.atualizar(request.nome().strip(), request.cor().strip(), request.preco(), request.estoque(), categoria);
        return resposta(produto);
    }

    @Transactional
    public void excluir(Long id) {
        produtos.delete(encontrarParaEscrita(id));
    }

    Produto encontrarParaEscrita(Long id) {
        return produtos.buscarParaEscrita(id).orElseThrow(ProdutoService::naoEncontrado);
    }

    private static ResponseStatusException naoEncontrado() {
        return new ResponseStatusException(NOT_FOUND, "Produto não encontrado.");
    }

    private static ProdutoDto.Response resposta(Produto produto) {
        return new ProdutoDto.Response(produto.getId(), produto.getNome(), produto.getCor(),
                produto.getPreco(), produto.getEstoque(), CategoriaService.resposta(produto.getCategoria()));
    }
}
