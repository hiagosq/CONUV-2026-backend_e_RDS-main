package br.com.conuv.crud_produtos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.conuv.crud_produtos.entity.Salgado;

public interface SalgadoRepository extends JpaRepository<Salgado, Integer> {

    @Query("select s from Salgado s where s.receita.id = :receitaId")
    List<Salgado> buscarPorReceita(@Param("receitaId") Integer receitaId);

    @Query("select count(s) from Salgado s where s.receita.id = :receitaId")
    long contarPorReceita(@Param("receitaId") Integer receitaId);
}
