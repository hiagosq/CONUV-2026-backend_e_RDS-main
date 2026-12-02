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

import br.com.conuv.crud_produtos.entity.Item;
import br.com.conuv.crud_produtos.service.ItemService;

@RestController
@RequestMapping("/itens")
@CrossOrigin(origins = "*")
public class ItemController {

    private final ItemService service;

    public ItemController(ItemService service) {
        this.service = service;
    }

    @GetMapping
    public List<Item> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Item buscar(@PathVariable("id") Integer id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Item> cadastrar(@RequestBody Item item) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(item));
    }

    @PutMapping("/{id}")
    public Item atualizar(@PathVariable("id") Integer id, @RequestBody Item item) {
        return service.atualizar(id, item);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable("id") Integer id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
