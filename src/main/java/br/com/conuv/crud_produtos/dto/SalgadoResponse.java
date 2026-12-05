package br.com.conuv.crud_produtos.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

import br.com.conuv.crud_produtos.entity.Salgado;
import br.com.conuv.crud_produtos.service.CustosExtrasCalculator;

public record SalgadoResponse(
        Integer id,
        String nome,
        Integer receitaId,
        String nomeReceita,
        BigDecimal margemLucro,
        BigDecimal custoUnitario,
        BigDecimal precoVenda,
        BigDecimal lucroUnitario,
        BigDecimal custoCompletoUnitario,
        BigDecimal precoSugerido,
        BigDecimal lucroSugerido) {

    public static SalgadoResponse de(Salgado s) {
        BigDecimal lucro = s.getPrecoVenda().subtract(s.getCustoUnitario()).setScale(2, RoundingMode.HALF_UP);
        // Custo completo de 1 salgado = (ingredientes + luz + água + funcionário) / rendimento
        BigDecimal custoCompleto = BigDecimal.ZERO;
        BigDecimal precoSugerido = BigDecimal.ZERO;
        BigDecimal lucroSugerido = BigDecimal.ZERO;
        if (s.getReceita().getRendimento() != null && s.getReceita().getRendimento() > 0) {
            custoCompleto = CustosExtrasCalculator.custoProducaoTotal(s.getReceita())
                    .divide(BigDecimal.valueOf(s.getReceita().getRendimento()), 4, RoundingMode.HALF_UP);
            // Preço = Custo / (1 - Margem), como na planilha. Só existe se a margem for menor que 100%.
            BigDecimal margem = s.getMargemLucro().divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);
            if (margem.compareTo(BigDecimal.ONE) < 0) {
                precoSugerido = custoCompleto.divide(BigDecimal.ONE.subtract(margem), 2, RoundingMode.HALF_UP);
                lucroSugerido = precoSugerido.subtract(custoCompleto).setScale(2, RoundingMode.HALF_UP);
            }
        }
        return new SalgadoResponse(
                s.getId(),
                s.getNome(),
                s.getReceita().getId(),
                s.getReceita().getNome(),
                s.getMargemLucro(),
                s.getCustoUnitario(),
                s.getPrecoVenda(),
                lucro,
                custoCompleto, precoSugerido, lucroSugerido);
    }
}
