package br.com.fiap.api_rest.controller;

import br.com.fiap.api_rest.dto.LocalidadeRequest;
import br.com.fiap.api_rest.dto.LocalidadeResponse;
import br.com.fiap.api_rest.service.LocalidadeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/localidades")
@Tag(name = "api-localidades")
public class LocalidadeController {
    private final LocalidadeService localidadeService;

    public LocalidadeController(LocalidadeService localidadeService) {
        this.localidadeService = localidadeService;
    }

    @Operation(summary = "Cria uma nova localidade")
    @PostMapping
    public ResponseEntity<LocalidadeResponse> createLocalidade(@Valid @RequestBody LocalidadeRequest request) {
        LocalidadeResponse localidadeSalva = localidadeService.create(request);
        return new ResponseEntity<>(localidadeSalva, HttpStatus.CREATED);
    }

    @Operation(summary = "Busca uma localidade por id")
    @GetMapping("/{id}")
    public ResponseEntity<LocalidadeResponse> readLocalidade(@PathVariable UUID id) {
        LocalidadeResponse localidade = localidadeService.read(id);
        if (localidade == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(localidade, HttpStatus.OK);
    }

    @Operation(summary = "Busca localidades por página")
    @GetMapping
    public ResponseEntity<Page<LocalidadeResponse>> readLocalidade(@RequestParam(defaultValue = "0") Integer pageNumber) {
        Pageable pageable = PageRequest.of(pageNumber, 10, Sort.by("nome").ascending());
        Page<LocalidadeResponse> localidades = localidadeService.read(pageable);
        if (localidades.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(localidades, HttpStatus.OK);
    }

    @Operation(summary = "Atualiza uma localidade por id")
    @PutMapping("/{id}")
    public ResponseEntity<LocalidadeResponse> updateLocalidade(@PathVariable UUID id,
                                                               @Valid @RequestBody LocalidadeRequest request) {
        LocalidadeResponse localidadeAtualizada = localidadeService.update(id, request);
        if (localidadeAtualizada == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(localidadeAtualizada, HttpStatus.OK);
    }

    @Operation(summary = "Exclui uma localidade por id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLocalidade(@PathVariable UUID id) {
        if (!localidadeService.delete(id)) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
