package br.com.conuv.crud_produtos.dto;

import java.math.BigDecimal;

/**
 * nome e rendimento são obrigatórios (como antes).
 * Os demais campos (luz, água e funcionário) são opcionais:
 * se não forem enviados (null), o valor já gravado na receita não é alterado.
 */
public record ReceitaRequest(
        String nome,
        Integer rendimento,
        BigDecimal tempoReceitaMin,
        BigDecimal tempoPreparoMin,
        BigDecimal potenciaAparelhoW,
        BigDecimal tempoUsoAparelhoMin,
        BigDecimal tarifaKwh,
        BigDecimal quantidadeAguaLitros,
        BigDecimal tempoLimpezaMin,
        BigDecimal tarifaAguaM3,
        BigDecimal valorHoraMaoDeObra) {
}
