package br.com.fiap.api_rest.service;

import br.com.fiap.api_rest.dto.EstoqueRequest;
import br.com.fiap.api_rest.dto.EstoqueResponse;
import br.com.fiap.api_rest.mapper.EstoqueMapper;
import br.com.fiap.api_rest.model.Estoque;
import br.com.fiap.api_rest.model.Localidade;
import br.com.fiap.api_rest.model.Produto;
import br.com.fiap.api_rest.repository.EstoqueRepository;
import br.com.fiap.api_rest.repository.LocalidadeRepository;
import br.com.fiap.api_rest.repository.ProdutoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class EstoqueService {
    private final EstoqueRepository estoqueRepository;
    private final ProdutoRepository produtoRepository;
    private final LocalidadeRepository localidadeRepository;
    private final EstoqueMapper estoqueMapper;

    public EstoqueService(EstoqueRepository estoqueRepository,
                          ProdutoRepository produtoRepository,
                          LocalidadeRepository localidadeRepository,
                          EstoqueMapper estoqueMapper) {
        this.estoqueRepository = estoqueRepository;
        this.produtoRepository = produtoRepository;
        this.localidadeRepository = localidadeRepository;
        this.estoqueMapper = estoqueMapper;
    }

    public EstoqueResponse criarOuAjustar(EstoqueRequest request) {
        Produto produto = produtoRepository.findById(request.produtoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
        Localidade localidade = localidadeRepository.findById(request.localidadeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Localidade não encontrada"));

        Estoque estoque = estoqueRepository
                .findByProdutoIdAndLocalidadeId(produto.getId(), localidade.getId())
                .orElseGet(() -> {
                    Estoque novo = new Estoque();
                    novo.setProduto(produto);
                    novo.setLocalidade(localidade);
                    return novo;
                });

        estoque.setQuantidade(request.quantidade());
        Estoque salvo = estoqueRepository.save(estoque);
        return estoqueMapper.estoqueToResponse(salvo);
    }

    public List<EstoqueResponse> listarPorProduto(UUID produtoId) {
        if (!produtoRepository.existsById(produtoId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado");
        }
        return estoqueRepository.findByProdutoId(produtoId)
                .stream()
                .map(estoqueMapper::estoqueToResponse)
                .toList();
    }

    public List<EstoqueResponse> listarPorLocalidade(UUID localidadeId) {
        if (!localidadeRepository.existsById(localidadeId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Localidade não encontrada");
        }
        return estoqueRepository.findByLocalidadeId(localidadeId)
                .stream()
                .map(estoqueMapper::estoqueToResponse)
                .toList();
    }

    public EstoqueResponse atualizarQuantidade(EstoqueRequest request) {
        Estoque estoque = estoqueRepository
                .findByProdutoIdAndLocalidadeId(request.produtoId(), request.localidadeId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Estoque não encontrado para o produto e localidade informados"
                ));
        estoque.setQuantidade(request.quantidade());
        Estoque atualizado = estoqueRepository.save(estoque);
        return estoqueMapper.estoqueToResponse(atualizado);
    }
}
