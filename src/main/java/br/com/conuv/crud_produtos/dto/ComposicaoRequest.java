package br.com.conuv.crud_produtos.dto;

import java.math.BigDecimal;

public record ComposicaoRequest(Integer itemId, BigDecimal quantidadeUsada) {
}
