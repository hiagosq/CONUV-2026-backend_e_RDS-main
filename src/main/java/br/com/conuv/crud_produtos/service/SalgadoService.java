package br.com.conuv.crud_produtos.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conuv.crud_produtos.dto.SalgadoRequest;
import br.com.conuv.crud_produtos.entity.Receita;
import br.com.conuv.crud_produtos.entity.Salgado;
import br.com.conuv.crud_produtos.repository.ReceitaRepository;
import br.com.conuv.crud_produtos.repository.SalgadoRepository;

@Service
public class SalgadoService {

    private final SalgadoRepository repository;
    private final ReceitaRepository receitaRepository;
    private final CalculoService calculo;

    public SalgadoService(SalgadoRepository repository, ReceitaRepository receitaRepository,
                          CalculoService calculo) {
        this.repository = repository;
        this.receitaRepository = receitaRepository;
        this.calculo = calculo;
    }

    public List<Salgado> listar() {
        return repository.findAll(Sort.by("nome"));
    }

    public Salgado buscar(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Salgado não encontrado."));
    }

    @Transactional
    public Salgado criar(SalgadoRequest dados) {
        Salgado salgado = new Salgado();
        aplicar(salgado, dados);
        return repository.save(salgado);
    }

    @Transactional
    public Salgado atualizar(Integer id, SalgadoRequest dados) {
        Salgado salgado = buscar(id);
        aplicar(salgado, dados);
        return repository.save(salgado);
    }

    @Transactional
    public void excluir(Integer id) {
        repository.delete(buscar(id));
    }

    private void aplicar(Salgado salgado, SalgadoRequest dados) {
        if (dados == null || dados.nome() == null || dados.nome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome do salgado.");
        }
        if (dados.receitaId() == null) {
            throw new IllegalArgumentException("Escolha a receita do salgado.");
        }
        if (dados.margemLucro() == null || dados.margemLucro().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("A margem de lucro não pode ser negativa.");
        }
        Receita receita = receitaRepository.findById(dados.receitaId())
                .orElseThrow(() -> new NoSuchElementException("Receita não encontrada."));

        salgado.setNome(dados.nome().trim());
        salgado.setReceita(receita);
        salgado.setMargemLucro(dados.margemLucro());
        calculo.recalcularSalgado(salgado);
    }
}
