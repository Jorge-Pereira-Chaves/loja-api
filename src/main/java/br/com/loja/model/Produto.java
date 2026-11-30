package br.com.loja.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produtos")
public class Produto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 40)
    private String cor;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal preco;

    @Column(nullable = false)
    private int estoque;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    protected Produto() {}

    public Produto(String nome, String cor, BigDecimal preco, int estoque, Categoria categoria) {
        atualizar(nome, cor, preco, estoque, categoria);
    }

    public void atualizar(String nome, String cor, BigDecimal preco, int estoque, Categoria categoria) {
        this.nome = nome;
        this.cor = cor;
        this.preco = preco;
        this.estoque = estoque;
        this.categoria = categoria;
    }

    public void baixarEstoque(int quantidade) { estoque -= quantidade; }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCor() { return cor; }
    public BigDecimal getPreco() { return preco; }
    public int getEstoque() { return estoque; }
    public Categoria getCategoria() { return categoria; }
}
