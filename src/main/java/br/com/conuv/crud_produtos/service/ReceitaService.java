package br.com.conuv.crud_produtos.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conuv.crud_produtos.dto.ComposicaoRequest;
import br.com.conuv.crud_produtos.dto.ReceitaRequest;
import br.com.conuv.crud_produtos.entity.Compoe;
import br.com.conuv.crud_produtos.entity.Item;
import br.com.conuv.crud_produtos.entity.Receita;
import br.com.conuv.crud_produtos.repository.ItemRepository;
import br.com.conuv.crud_produtos.repository.ReceitaRepository;
import br.com.conuv.crud_produtos.repository.SalgadoRepository;

@Service
public class ReceitaService {

    private final ReceitaRepository repository;
    private final ItemRepository itemRepository;
    private final SalgadoRepository salgadoRepository;
    private final CalculoService calculo;

    public ReceitaService(ReceitaRepository repository, ItemRepository itemRepository,
                          SalgadoRepository salgadoRepository, CalculoService calculo) {
        this.repository = repository;
        this.itemRepository = itemRepository;
        this.salgadoRepository = salgadoRepository;
        this.calculo = calculo;
    }

    public List<Receita> listar() {
        return repository.findAll(Sort.by("nome"));
    }

    public Receita buscar(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Receita não encontrada."));
    }

    @Transactional
    public Receita criar(ReceitaRequest dados) {
        validar(dados);
        Receita receita = new Receita();
        receita.setNome(dados.nome().trim());
        receita.setRendimento(dados.rendimento());
        aplicarCustosExtras(receita, dados);
        return repository.save(receita);
    }

    @Transactional
    public Receita atualizar(Integer id, ReceitaRequest dados) {
        validar(dados);
        Receita receita = buscar(id);
        receita.setNome(dados.nome().trim());
        receita.setRendimento(dados.rendimento());
        aplicarCustosExtras(receita, dados);
        repository.save(receita);
        // o rendimento mudou: o custo por salgado muda
        calculo.recalcularSalgadosDaReceita(receita);
        return receita;
    }

    @Transactional
    public void excluir(Integer id) {
        Receita receita = buscar(id);
        if (salgadoRepository.contarPorReceita(id) > 0) {
            throw new IllegalStateException("Não é possível excluir: há salgados usando esta receita.");
        }
        repository.delete(receita);
    }

    /** Coloca um item na receita (ou troca a quantidade, se ele já estiver nela). */
    @Transactional
    public Receita adicionarItem(Integer receitaId, ComposicaoRequest dados) {
        if (dados == null || dados.itemId() == null) {
            throw new IllegalArgumentException("Escolha um item.");
        }
        if (dados.quantidadeUsada() == null || dados.quantidadeUsada().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A quantidade usada deve ser maior que zero.");
        }
        Receita receita = buscar(receitaId);
        Item item = itemRepository.findById(dados.itemId())
                .orElseThrow(() -> new NoSuchElementException("Item não encontrado."));

        Compoe existente = null;
        for (Compoe c : receita.getItens()) {
            if (c.getItem().getId().equals(item.getId())) {
                existente = c;
                break;
            }
        }
        if (existente != null) {
            existente.setQuantidadeUsada(dados.quantidadeUsada());
        } else {
            receita.getItens().add(new Compoe(receita, item, dados.quantidadeUsada()));
        }

        calculo.recalcularReceita(receita);
        calculo.recalcularSalgadosDaReceita(receita);
        return receita;
    }

    @Transactional
    public Receita removerItem(Integer receitaId, Integer itemId) {
        Receita receita = buscar(receitaId);
        receita.getItens().removeIf(c -> c.getItem().getId().equals(itemId));
        calculo.recalcularReceita(receita);
        calculo.recalcularSalgadosDaReceita(receita);
        return receita;
    }

    /** Copia os dados de luz, água e funcionário (só os que vieram preenchidos). */
    private void aplicarCustosExtras(Receita receita, ReceitaRequest d) {
        if (d.tempoReceitaMin() != null) receita.setTempoReceitaMin(naoNegativo(d.tempoReceitaMin(), "Tempo da receita"));
        if (d.tempoPreparoMin() != null) receita.setTempoPreparoMin(naoNegativo(d.tempoPreparoMin(), "Tempo de preparo"));
        if (d.potenciaAparelhoW() != null) receita.setPotenciaAparelhoW(naoNegativo(d.potenciaAparelhoW(), "Potência do aparelho"));
        if (d.tempoUsoAparelhoMin() != null) receita.setTempoUsoAparelhoMin(naoNegativo(d.tempoUsoAparelhoMin(), "Tempo de uso do aparelho"));
        if (d.tarifaKwh() != null) receita.setTarifaKwh(naoNegativo(d.tarifaKwh(), "Valor do kWh"));
        if (d.quantidadeAguaLitros() != null) receita.setQuantidadeAguaLitros(naoNegativo(d.quantidadeAguaLitros(), "Quantidade de água"));
        if (d.tempoLimpezaMin() != null) receita.setTempoLimpezaMin(naoNegativo(d.tempoLimpezaMin(), "Tempo de limpeza"));
        if (d.tarifaAguaM3() != null) receita.setTarifaAguaM3(naoNegativo(d.tarifaAguaM3(), "Tarifa da água"));
        if (d.valorHoraMaoDeObra() != null) receita.setValorHoraMaoDeObra(naoNegativo(d.valorHoraMaoDeObra(), "Valor da mão de obra"));
    }

    private BigDecimal naoNegativo(BigDecimal valor, String campo) {
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(campo + " não pode ser negativo.");
        }
        return valor;
    }

    private void validar(ReceitaRequest r) {
        if (r == null || r.nome() == null || r.nome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome da receita.");
        }
        if (r.rendimento() == null || r.rendimento() <= 0) {
            throw new IllegalArgumentException("O rendimento deve ser maior que zero.");
        }
    }
}
