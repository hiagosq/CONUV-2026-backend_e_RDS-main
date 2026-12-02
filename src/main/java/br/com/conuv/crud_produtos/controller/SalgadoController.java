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

import br.com.conuv.crud_produtos.dto.SalgadoRequest;
import br.com.conuv.crud_produtos.dto.SalgadoResponse;
import br.com.conuv.crud_produtos.service.SalgadoService;

@RestController
@RequestMapping("/salgados")
@CrossOrigin(origins = "*")
public class SalgadoController {

    private final SalgadoService service;

    public SalgadoController(SalgadoService service) {
        this.service = service;
    }

    @GetMapping
    public List<SalgadoResponse> listar() {
        return service.listar().stream().map(SalgadoResponse::de).toList();
    }

    @GetMapping("/{id}")
    public SalgadoResponse buscar(@PathVariable("id") Integer id) {
        return SalgadoResponse.de(service.buscar(id));
    }

    @PostMapping
    public ResponseEntity<SalgadoResponse> cadastrar(@RequestBody SalgadoRequest dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(SalgadoResponse.de(service.criar(dados)));
    }

    @PutMapping("/{id}")
    public SalgadoResponse atualizar(@PathVariable("id") Integer id, @RequestBody SalgadoRequest dados) {
        return SalgadoResponse.de(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable("id") Integer id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
