package br.com.conuv.crud_produtos.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import br.com.conuv.crud_produtos.entity.Receita;

public final class CustosExtrasCalculator {

    private static final BigDecimal SESSENTA = BigDecimal.valueOf(60);
    private static final BigDecimal CEM = BigDecimal.valueOf(100);
    private static final BigDecimal MIL = BigDecimal.valueOf(1000);
    private static final int PRECISAO = 10;

    private CustosExtrasCalculator() {
    }

    public record Resultado(BigDecimal luz, BigDecimal agua, BigDecimal funcionario) {
        public BigDecimal total() {
            return luz.add(agua).add(funcionario);
        }
    }

    public static Resultado calcular(Receita r) {
        BigDecimal tempoReceita = valor(r.getTempoReceitaMin());
        BigDecimal tempoPreparo = valor(r.getTempoPreparoMin());

        // ---- LUZ ----
        BigDecimal horasAparelho = tempoReceita.add(valor(r.getTempoUsoAparelhoMin()))
                .divide(SESSENTA, PRECISAO, RoundingMode.HALF_UP);
        BigDecimal kwh = valor(r.getPotenciaAparelhoW()).multiply(horasAparelho)
                .divide(MIL, PRECISAO, RoundingMode.HALF_UP);
        BigDecimal luz = kwh.multiply(valor(r.getTarifaKwh())).setScale(2, RoundingMode.HALF_UP);

        // ---- ÁGUA ----
        BigDecimal metrosCubicos = valor(r.getQuantidadeAguaLitros()).divide(MIL, PRECISAO, RoundingMode.HALF_UP);
        BigDecimal agua = valor(r.getTempoLimpezaMin()).add(tempoReceita).add(metrosCubicos)
                .divide(CEM, PRECISAO, RoundingMode.HALF_UP)
                .multiply(valor(r.getTarifaAguaM3()))
                .setScale(2, RoundingMode.HALF_UP);

        // ---- FUNCIONÁRIO ----
        BigDecimal horasTrabalhadas = tempoPreparo.add(tempoReceita)
                .divide(SESSENTA, PRECISAO, RoundingMode.HALF_UP);
        BigDecimal funcionario = valor(r.getValorHoraMaoDeObra()).multiply(horasTrabalhadas)
                .setScale(2, RoundingMode.HALF_UP);

        return new Resultado(luz, agua, funcionario);
    }

    /** Custo da receita inteira: ingredientes (já existente) + luz + água + funcionário. */
    public static BigDecimal custoProducaoTotal(Receita r) {
        return r.getCustoTotal().add(calcular(r).total());
    }

    private static BigDecimal valor(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
