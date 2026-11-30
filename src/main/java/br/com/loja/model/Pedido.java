package br.com.loja.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario cliente;

    @Column(nullable = false)
    private Instant criadoEm;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<ItemPedido> itens = new ArrayList<>();

    protected Pedido() {}

    public Pedido(Usuario cliente, Instant criadoEm) {
        this.cliente = cliente;
        this.criadoEm = criadoEm;
    }

    public void adicionarItem(Produto produto, int quantidade) {
        itens.add(new ItemPedido(this, produto, quantidade));
    }

    public Long getId() { return id; }
    public Usuario getCliente() { return cliente; }
    public Instant getCriadoEm() { return criadoEm; }
    public List<ItemPedido> getItens() { return List.copyOf(itens); }
}
