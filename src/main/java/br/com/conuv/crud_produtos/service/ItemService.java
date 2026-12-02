package br.com.conuv.crud_produtos.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conuv.crud_produtos.entity.Item;
import br.com.conuv.crud_produtos.repository.CompoeRepository;
import br.com.conuv.crud_produtos.repository.ItemRepository;

@Service
public class ItemService {

    private final ItemRepository repository;
    private final CompoeRepository compoeRepository;
    private final CalculoService calculo;

    public ItemService(ItemRepository repository, CompoeRepository compoeRepository, CalculoService calculo) {
        this.repository = repository;
        this.compoeRepository = compoeRepository;
        this.calculo = calculo;
    }

    public List<Item> listar() {
        return repository.findAll(Sort.by("nome"));
    }

    public Item buscar(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Item não encontrado."));
    }

    @Transactional
    public Item salvar(Item dados) {
        validar(dados);
        dados.setId(null);
        dados.setNome(dados.getNome().trim());
        calculo.calcularPrecoUnitario(dados);
        return repository.save(dados);
    }

    @Transactional
    public Item atualizar(Integer id, Item dados) {
        validar(dados);
        Item existente = buscar(id);
        existente.setNome(dados.getNome().trim());
        existente.setUnidadeMedida(dados.getUnidadeMedida());
        existente.setQuantidadeEmbalagem(dados.getQuantidadeEmbalagem());
        existente.setPrecoEmbalagem(dados.getPrecoEmbalagem());
        calculo.calcularPrecoUnitario(existente);
        repository.save(existente);

        // o preço mudou: receitas e salgados que usam este item precisam ser recalculados
        calculo.recalcularDependentesDoItem(id);
        return existente;
    }

    @Transactional
    public void excluir(Integer id) {
        Item item = buscar(id);
        if (compoeRepository.contarPorItem(id) > 0) {
            throw new IllegalStateException("Não é possível excluir: este item faz parte de uma receita.");
        }
        repository.delete(item);
    }

    private void validar(Item i) {
        if (i == null || i.getNome() == null || i.getNome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome do item.");
        }
        if (i.getUnidadeMedida() == null || i.getUnidadeMedida().isBlank()) {
            throw new IllegalArgumentException("Informe a unidade de medida.");
        }
        if (i.getQuantidadeEmbalagem() == null || i.getQuantidadeEmbalagem().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("A quantidade da embalagem deve ser maior que zero.");
        }
        if (i.getPrecoEmbalagem() == null || i.getPrecoEmbalagem().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O preço da embalagem não pode ser negativo.");
        }
    }
}
