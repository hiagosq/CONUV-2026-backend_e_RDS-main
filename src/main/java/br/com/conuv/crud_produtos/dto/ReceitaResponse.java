package br.com.conuv.crud_produtos.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

import br.com.conuv.crud_produtos.entity.Compoe;
import br.com.conuv.crud_produtos.entity.Receita;

public record ReceitaResponse(
        Integer id,
        String nome,
        Integer rendimento,
        BigDecimal custoTotal,
        BigDecimal custoPorUnidade,
        List<Ingrediente> ingredientes) {

    public record Ingrediente(
            Integer itemId,
            String nomeItem,
            String unidadeMedida,
            BigDecimal quantidadeUsada,
            BigDecimal precoUnitario,
            BigDecimal custo) {

        static Ingrediente de(Compoe c) {
            BigDecimal custo = c.getQuantidadeUsada()
                    .multiply(c.getItem().getPrecoUnitario())
                    .setScale(2, RoundingMode.HALF_UP);
            return new Ingrediente(
                    c.getItem().getId(),
                    c.getItem().getNome(),
                    c.getItem().getUnidadeMedida(),
                    c.getQuantidadeUsada(),
                    c.getItem().getPrecoUnitario(),
                    custo);
        }
    }

    public static ReceitaResponse de(Receita r) {
        List<Ingrediente> lista = r.getItens().stream()
                .map(Ingrediente::de)
                .sorted(Comparator.comparing(Ingrediente::nomeItem, String.CASE_INSENSITIVE_ORDER))
                .toList();
        BigDecimal porUnidade = r.getRendimento() == null || r.getRendimento() <= 0
                ? BigDecimal.ZERO
                : r.getCustoTotal().divide(BigDecimal.valueOf(r.getRendimento()), 4, RoundingMode.HALF_UP);
        return new ReceitaResponse(r.getId(), r.getNome(), r.getRendimento(),
                r.getCustoTotal(), porUnidade, lista);
    }
}
