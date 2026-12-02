package br.com.conuv.crud_produtos.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

import br.com.conuv.crud_produtos.entity.Salgado;

public record SalgadoResponse(
        Integer id,
        String nome,
        Integer receitaId,
        String nomeReceita,
        BigDecimal margemLucro,
        BigDecimal custoUnitario,
        BigDecimal precoVenda,
        BigDecimal lucroUnitario) {

    public static SalgadoResponse de(Salgado s) {
        BigDecimal lucro = s.getPrecoVenda().subtract(s.getCustoUnitario()).setScale(2, RoundingMode.HALF_UP);
        return new SalgadoResponse(
                s.getId(),
                s.getNome(),
                s.getReceita().getId(),
                s.getReceita().getNome(),
                s.getMargemLucro(),
                s.getCustoUnitario(),
                s.getPrecoVenda(),
                lucro);
    }
}
