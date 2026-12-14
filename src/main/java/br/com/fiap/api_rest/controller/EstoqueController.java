package br.com.fiap.api_rest.controller;

import br.com.fiap.api_rest.dto.EstoqueRequest;
import br.com.fiap.api_rest.dto.EstoqueResponse;
import br.com.fiap.api_rest.service.EstoqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/estoques")
@Tag(name = "api-estoques")
public class EstoqueController {
    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @Operation(summary = "Cria ou ajusta o estoque de um produto em uma localidade")
    @PostMapping
    public ResponseEntity<EstoqueResponse> criarOuAjustarEstoque(@Valid @RequestBody EstoqueRequest request) {
        EstoqueResponse response = estoqueService.criarOuAjustar(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(summary = "Lista as quantidades em estoque de um produto por localidade")
    @GetMapping("/produto/{id}")
    public ResponseEntity<List<EstoqueResponse>> listarPorProduto(@PathVariable UUID id) {
        List<EstoqueResponse> estoques = estoqueService.listarPorProduto(id);
        return new ResponseEntity<>(estoques, HttpStatus.OK);
    }

    @Operation(summary = "Lista os produtos em estoque de uma localidade")
    @GetMapping("/localidade/{id}")
    public ResponseEntity<List<EstoqueResponse>> listarPorLocalidade(@PathVariable UUID id) {
        List<EstoqueResponse> estoques = estoqueService.listarPorLocalidade(id);
        return new ResponseEntity<>(estoques, HttpStatus.OK);
    }

    @Operation(summary = "Atualiza a quantidade em estoque de um produto em uma localidade")
    @PutMapping
    public ResponseEntity<EstoqueResponse> atualizarQuantidade(@Valid @RequestBody EstoqueRequest request) {
        EstoqueResponse response = estoqueService.atualizarQuantidade(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
