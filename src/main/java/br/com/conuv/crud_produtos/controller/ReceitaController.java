package br.com.conuv.crud_produtos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.conuv.crud_produtos.dto.ComposicaoRequest;
import br.com.conuv.crud_produtos.dto.ReceitaRequest;
import br.com.conuv.crud_produtos.dto.ReceitaResponse;
import br.com.conuv.crud_produtos.service.ReceitaService;

@RestController
@RequestMapping("/receitas")
@CrossOrigin(origins = "*")
public class ReceitaController {

    private final ReceitaService service;

    public ReceitaController(ReceitaService service) {
        this.service = service;
    }

    @GetMapping
    public List<ReceitaResponse> listar() {
        return service.listar().stream().map(ReceitaResponse::de).toList();
    }

    @GetMapping("/{id}")
    public ReceitaResponse buscar(@PathVariable("id") Integer id) {
        return ReceitaResponse.de(service.buscar(id));
    }

    @PostMapping
    public ResponseEntity<ReceitaResponse> criar(@RequestBody ReceitaRequest dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ReceitaResponse.de(service.criar(dados)));
    }

    @PutMapping("/{id}")
    public ReceitaResponse atualizar(@PathVariable("id") Integer id, @RequestBody ReceitaRequest dados) {
        return ReceitaResponse.de(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable("id") Integer id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/itens")
    public ReceitaResponse adicionarItem(@PathVariable("id") Integer id, @RequestBody ComposicaoRequest dados) {
        return ReceitaResponse.de(service.adicionarItem(id, dados));
    }

    @DeleteMapping("/{id}/itens/{itemId}")
    public ReceitaResponse removerItem(@PathVariable("id") Integer id, @PathVariable("itemId") Integer itemId) {
        return ReceitaResponse.de(service.removerItem(id, itemId));
    }
}
