package br.com.loja.service;

import br.com.loja.dto.PedidoDto;
import br.com.loja.model.Pedido;
import br.com.loja.repository.PedidoRepository;
import br.com.loja.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.TreeMap;

import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class PedidoService {
    private final PedidoRepository pedidos;
    private final UsuarioRepository usuarios;
    private final ProdutoService produtos;

    public PedidoService(PedidoRepository pedidos, UsuarioRepository usuarios, ProdutoService produtos) {
        this.pedidos = pedidos;
        this.usuarios = usuarios;
        this.produtos = produtos;
    }

    @Transactional
    public PedidoDto.Response criar(String email, PedidoDto.Request request) {
        var cliente = usuarios.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Conta indisponível."));
        var pedido = new Pedido(cliente, Instant.now());

        // Bloqueia os produtos pela mesma ordem em todos os pedidos concorrentes.
        var quantidades = new TreeMap<Long, Integer>();
        for (var item : request.itens()) {
            if (quantidades.putIfAbsent(item.produtoId(), item.quantidade()) != null) {
                throw new ResponseStatusException(BAD_REQUEST, "Informe cada produto uma única vez.");
            }
        }

        for (var item : quantidades.entrySet()) {
            var produto = produtos.encontrarParaEscrita(item.getKey());
            int quantidade = item.getValue();
            if (produto.getEstoque() < quantidade) {
                throw new ResponseStatusException(CONFLICT, "Estoque insuficiente para " + produto.getNome() + ".");
            }
            pedido.adicionarItem(produto, quantidade);
            produto.baixarEstoque(quantidade);
        }

        return resposta(pedidos.save(pedido));
    }

    public List<PedidoDto.Response> listar(String email, boolean admin) {
        var lista = admin ? pedidos.findAllByOrderByIdDesc() : pedidos.findByClienteEmailOrderByIdDesc(email);
        return lista.stream().map(PedidoService::resposta).toList();
    }

    private static PedidoDto.Response resposta(Pedido pedido) {
        var itens = pedido.getItens().stream()
                .map(item -> new PedidoDto.ItemResponse(item.getProdutoId(), item.getNomeProduto(),
                        item.getQuantidade(), item.getPrecoUnitario()))
                .toList();
        var total = itens.stream()
                .map(item -> item.precoUnitario().multiply(BigDecimal.valueOf(item.quantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PedidoDto.Response(pedido.getId(), pedido.getCliente().getEmail(), pedido.getCriadoEm(), itens, total);
    }
}
