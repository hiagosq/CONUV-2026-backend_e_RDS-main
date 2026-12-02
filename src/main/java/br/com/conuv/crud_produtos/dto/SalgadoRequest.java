package br.com.conuv.crud_produtos.dto;

import java.math.BigDecimal;

public record SalgadoRequest(String nome, Integer receitaId, BigDecimal margemLucro) {
}
