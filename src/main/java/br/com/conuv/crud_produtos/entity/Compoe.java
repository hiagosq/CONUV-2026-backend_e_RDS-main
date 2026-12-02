package br.com.conuv.crud_produtos.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "compoe")
public class Compoe {

    @EmbeddedId
    private CompoeId id = new CompoeId();

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @MapsId("itemId")
    @JoinColumn(name = "id_item")
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("receitaId")
    @JoinColumn(name = "id_receita")
    private Receita receita;

    @Column(name = "quantidade_usada", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantidadeUsada;

    public Compoe() {
    }

    public Compoe(Receita receita, Item item, BigDecimal quantidadeUsada) {
        this.receita = receita;
        this.item = item;
        this.quantidadeUsada = quantidadeUsada;
        this.id = new CompoeId(item.getId(), receita.getId());
    }

    public CompoeId getId() { return id; }
    public void setId(CompoeId id) { this.id = id; }

    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }

    public Receita getReceita() { return receita; }
    public void setReceita(Receita receita) { this.receita = receita; }

    public BigDecimal getQuantidadeUsada() { return quantidadeUsada; }
    public void setQuantidadeUsada(BigDecimal quantidadeUsada) { this.quantidadeUsada = quantidadeUsada; }
}
