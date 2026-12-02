package br.com.conuv.crud_produtos.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

import br.com.conuv.crud_produtos.entity.Compoe;
import br.com.conuv.crud_produtos.entity.Item;
import br.com.conuv.crud_produtos.entity.Receita;
import br.com.conuv.crud_produtos.entity.Salgado;
import br.com.conuv.crud_produtos.repository.ReceitaRepository;
import br.com.conuv.crud_produtos.repository.SalgadoRepository;

@Service
public class CalculoService {

    private final ReceitaRepository receitaRepository;
    private final SalgadoRepository salgadoRepository;

    public CalculoService(ReceitaRepository receitaRepository, SalgadoRepository salgadoRepository) {
        this.receitaRepository = receitaRepository;
        this.salgadoRepository = salgadoRepository;
    }

    public void calcularPrecoUnitario(Item item) {
        item.setPrecoUnitario(
                item.getPrecoEmbalagem().divide(item.getQuantidadeEmbalagem(), 6, RoundingMode.HALF_UP));
    }

    public void recalcularReceita(Receita receita) {
        BigDecimal total = BigDecimal.ZERO;
        for (Compoe c : receita.getItens()) {
            total = total.add(c.getQuantidadeUsada().multiply(c.getItem().getPrecoUnitario()));
        }
        receita.setCustoTotal(total.setScale(2, RoundingMode.HALF_UP));
    }

    public void recalcularSalgado(Salgado salgado) {
        Receita receita = salgado.getReceita();
        BigDecimal custo = receita.getCustoTotal()
                .divide(BigDecimal.valueOf(receita.getRendimento()), 4, RoundingMode.HALF_UP);
        salgado.setCustoUnitario(custo);

        BigDecimal fator = BigDecimal.ONE.add(
                salgado.getMargemLucro().divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
        salgado.setPrecoVenda(custo.multiply(fator).setScale(2, RoundingMode.HALF_UP));
    }

    /** Depois que uma receita muda: atualiza os salgados que usam essa receita. */
    public void recalcularSalgadosDaReceita(Receita receita) {
        for (Salgado s : salgadoRepository.buscarPorReceita(receita.getId())) {
            recalcularSalgado(s);
        }
    }

    /** Depois que o preço de um item muda: atualiza receitas e salgados que dependem dele. */
    public void recalcularDependentesDoItem(Integer itemId) {
        for (Receita r : receitaRepository.buscarPorItem(itemId)) {
            recalcularReceita(r);
            recalcularSalgadosDaReceita(r);
        }
    }
}
