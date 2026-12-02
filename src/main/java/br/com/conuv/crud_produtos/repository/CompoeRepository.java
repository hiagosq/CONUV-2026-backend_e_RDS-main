package br.com.conuv.crud_produtos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.conuv.crud_produtos.entity.Compoe;
import br.com.conuv.crud_produtos.entity.CompoeId;

public interface CompoeRepository extends JpaRepository<Compoe, CompoeId> {

    /** Quantas receitas usam este item */
    @Query("select count(c) from Compoe c where c.item.id = :itemId")
    long contarPorItem(@Param("itemId") Integer itemId);
}
