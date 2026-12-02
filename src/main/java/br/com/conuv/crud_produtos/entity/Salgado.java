package br.com.conuv.crud_produtos.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Tabela SALGADO*/
@Entity
@Table(name = "salgado")
public class Salgado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_salgado")
    private Integer id;

    @Column(name = "nome_salgado", nullable = false, length = 120)
    private String nome;

    /** Informado pelo usuário, em %. */
    @Column(name = "margem_lucro", nullable = false, precision = 8, scale = 2)
    private BigDecimal margemLucro;

    /** CALCULADO: custo_total da receita / rendimento */
    @Column(name = "custo_unitario", nullable = false, precision = 12, scale = 4)
    private BigDecimal custoUnitario = BigDecimal.ZERO;

    /** CALCULADO: custo_unitario x (1 + margem_lucro / 100) */
    @Column(name = "preco_venda", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoVenda = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_receita")
    private Receita receita;

    public Salgado() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public BigDecimal getMargemLucro() { return margemLucro; }
    public void setMargemLucro(BigDecimal margemLucro) { this.margemLucro = margemLucro; }

    public BigDecimal getCustoUnitario() { return custoUnitario; }
    public void setCustoUnitario(BigDecimal custoUnitario) { this.custoUnitario = custoUnitario; }

    public BigDecimal getPrecoVenda() { return precoVenda; }
    public void setPrecoVenda(BigDecimal precoVenda) { this.precoVenda = precoVenda; }

    public Receita getReceita() { return receita; }
    public void setReceita(Receita receita) { this.receita = receita; }
}
