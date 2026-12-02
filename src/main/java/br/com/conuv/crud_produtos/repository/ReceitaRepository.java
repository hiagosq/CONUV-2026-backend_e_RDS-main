package br.com.conuv.crud_produtos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.conuv.crud_produtos.entity.Receita;

public interface ReceitaRepository extends JpaRepository<Receita, Integer> {

    /** Receitas que usam determinado item. */
    @Query("select distinct c.receita from Compoe c where c.item.id = :itemId")
    List<Receita> buscarPorItem(@Param("itemId") Integer itemId);
}
