package br.com.conuv.crud_produtos.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class CompoeId implements Serializable {

    @Column(name = "id_item")
    private Integer itemId;

    @Column(name = "id_receita")
    private Integer receitaId;

    public CompoeId() {
    }

    public CompoeId(Integer itemId, Integer receitaId) {
        this.itemId = itemId;
        this.receitaId = receitaId;
    }

    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }

    public Integer getReceitaId() { return receitaId; }
    public void setReceitaId(Integer receitaId) { this.receitaId = receitaId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CompoeId)) return false;
        CompoeId outro = (CompoeId) o;
        return Objects.equals(itemId, outro.itemId) && Objects.equals(receitaId, outro.receitaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemId, receitaId);
    }
}
