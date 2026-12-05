package br.com.conuv.crud_produtos.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/** Tabela RECEITA*/
@Entity
@Table(name = "receita")
public class Receita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_receita")
    private Integer id;

    @Column(name = "nome_receita", nullable = false, length = 120)
    private String nome;

    /** Quantos salgados a receita completa rende */
    @Column(name = "rendimento", nullable = false)
    private Integer rendimento;

    /** Soma de todos os itens */
    @Column(name = "custo_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal custoTotal = BigDecimal.ZERO;

    @OneToMany(mappedBy = "receita", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Compoe> itens = new ArrayList<>();

    // ===== Dados para o cálculo de LUZ, ÁGUA e FUNCIONÁRIO (opcionais) =====

    /** Tempo da receita em minutos (ex.: tempo no forno) */
    @Column(name = "tempo_receita_min", precision = 10, scale = 2)
    private BigDecimal tempoReceitaMin;

    /** Tempo de preparo e embalamento em minutos */
    @Column(name = "tempo_preparo_min", precision = 10, scale = 2)
    private BigDecimal tempoPreparoMin;

    /** Potência do aparelho em Watts */
    @Column(name = "potencia_aparelho_w", precision = 10, scale = 2)
    private BigDecimal potenciaAparelhoW;

    /** Tempo de uso do aparelho em minutos */
    @Column(name = "tempo_uso_aparelho_min", precision = 10, scale = 2)
    private BigDecimal tempoUsoAparelhoMin;

    /** Valor do kWh (R$) */
    @Column(name = "tarifa_kwh", precision = 10, scale = 4)
    private BigDecimal tarifaKwh;

    /** Quantidade de água usada na receita, em litros */
    @Column(name = "quantidade_agua_litros", precision = 12, scale = 3)
    private BigDecimal quantidadeAguaLitros;

    /** Tempo de limpeza em minutos */
    @Column(name = "tempo_limpeza_min", precision = 10, scale = 2)
    private BigDecimal tempoLimpezaMin;

    /** Tarifa da água por m³ (R$) */
    @Column(name = "tarifa_agua_m3", precision = 10, scale = 4)
    private BigDecimal tarifaAguaM3;

    /** Valor da mão de obra por hora (R$) */
    @Column(name = "valor_hora_mao_de_obra", precision = 10, scale = 2)
    private BigDecimal valorHoraMaoDeObra;

    public Receita() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getRendimento() { return rendimento; }
    public void setRendimento(Integer rendimento) { this.rendimento = rendimento; }

    public BigDecimal getCustoTotal() { return custoTotal; }
    public void setCustoTotal(BigDecimal custoTotal) { this.custoTotal = custoTotal; }

    public List<Compoe> getItens() { return itens; }
    public void setItens(List<Compoe> itens) { this.itens = itens; }

    public BigDecimal getTempoReceitaMin() { return tempoReceitaMin; }
    public void setTempoReceitaMin(BigDecimal tempoReceitaMin) { this.tempoReceitaMin = tempoReceitaMin; }

    public BigDecimal getTempoPreparoMin() { return tempoPreparoMin; }
    public void setTempoPreparoMin(BigDecimal tempoPreparoMin) { this.tempoPreparoMin = tempoPreparoMin; }

    public BigDecimal getPotenciaAparelhoW() { return potenciaAparelhoW; }
    public void setPotenciaAparelhoW(BigDecimal potenciaAparelhoW) { this.potenciaAparelhoW = potenciaAparelhoW; }

    public BigDecimal getTempoUsoAparelhoMin() { return tempoUsoAparelhoMin; }
    public void setTempoUsoAparelhoMin(BigDecimal tempoUsoAparelhoMin) { this.tempoUsoAparelhoMin = tempoUsoAparelhoMin; }

    public BigDecimal getTarifaKwh() { return tarifaKwh; }
    public void setTarifaKwh(BigDecimal tarifaKwh) { this.tarifaKwh = tarifaKwh; }

    public BigDecimal getQuantidadeAguaLitros() { return quantidadeAguaLitros; }
    public void setQuantidadeAguaLitros(BigDecimal quantidadeAguaLitros) { this.quantidadeAguaLitros = quantidadeAguaLitros; }

    public BigDecimal getTempoLimpezaMin() { return tempoLimpezaMin; }
    public void setTempoLimpezaMin(BigDecimal tempoLimpezaMin) { this.tempoLimpezaMin = tempoLimpezaMin; }

    public BigDecimal getTarifaAguaM3() { return tarifaAguaM3; }
    public void setTarifaAguaM3(BigDecimal tarifaAguaM3) { this.tarifaAguaM3 = tarifaAguaM3; }

    public BigDecimal getValorHoraMaoDeObra() { return valorHoraMaoDeObra; }
    public void setValorHoraMaoDeObra(BigDecimal valorHoraMaoDeObra) { this.valorHoraMaoDeObra = valorHoraMaoDeObra; }
}
