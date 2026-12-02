package br.com.conuv.crud_produtos.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "itens")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item")
    private Integer id;

    @Column(name = "nome_item", nullable = false, length = 120)
    private String nome;

    /** g, ml ou un */
    @Column(name = "unidade_medida", nullable = false, length = 10)
    private String unidadeMedida;

    /** Quanto vem na embalagem (ex.: 5000 g) */
    @Column(name = "quantidade_embalagem", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidadeEmbalagem;

    /** Quanto custa a embalagem (ex.: R$ 22,00) */
    @Column(name = "preco_embalagem", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoEmbalagem;

    /** Custo de 1 g / 1 ml / 1 un*/
    @Column(name = "preco_unitario", nullable = false, precision = 14, scale = 6)
    private BigDecimal precoUnitario = BigDecimal.ZERO;

    public Item() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getUnidadeMedida() { return unidadeMedida; }
    public void setUnidadeMedida(String unidadeMedida) { this.unidadeMedida = unidadeMedida; }

    public BigDecimal getQuantidadeEmbalagem() { return quantidadeEmbalagem; }
    public void setQuantidadeEmbalagem(BigDecimal quantidadeEmbalagem) { this.quantidadeEmbalagem = quantidadeEmbalagem; }

    public BigDecimal getPrecoEmbalagem() { return precoEmbalagem; }
    public void setPrecoEmbalagem(BigDecimal precoEmbalagem) { this.precoEmbalagem = precoEmbalagem; }

    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }
}
