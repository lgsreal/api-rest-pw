package br.com.fiap.api_rest.service;

import br.com.fiap.api_rest.dto.LocalidadeRequest;
import br.com.fiap.api_rest.dto.LocalidadeResponse;
import br.com.fiap.api_rest.mapper.LocalidadeMapper;
import br.com.fiap.api_rest.model.Localidade;
import br.com.fiap.api_rest.repository.LocalidadeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class LocalidadeService {
    private final LocalidadeRepository localidadeRepository;
    private final LocalidadeMapper localidadeMapper;

    public LocalidadeService(LocalidadeRepository localidadeRepository, LocalidadeMapper localidadeMapper) {
        this.localidadeRepository = localidadeRepository;
        this.localidadeMapper = localidadeMapper;
    }

    public LocalidadeResponse create(LocalidadeRequest request) {
        Localidade localidade = new Localidade();
        localidade.setNome(request.nome());
        localidade.setCidade(request.cidade());
        localidade.setEstado(request.estado());
        localidade.setEndereco(request.endereco());
        localidade.setCep(request.cep());
        localidade.setAtivo(request.ativo() != null ? request.ativo() : true);
        Localidade salva = localidadeRepository.save(localidade);
        return localidadeMapper.localidadeToResponse(salva);
    }

    public LocalidadeResponse read(UUID id) {
        Optional<Localidade> localidade = localidadeRepository.findById(id);
        return localidade.map(localidadeMapper::localidadeToResponse).orElse(null);
    }

    public Page<LocalidadeResponse> read(Pageable pageable) {
        return localidadeRepository
                .findAll(pageable)
                .map(localidadeMapper::localidadeToListaResponse);
    }

    public LocalidadeResponse update(UUID id, LocalidadeRequest request) {
        Optional<Localidade> existente = localidadeRepository.findById(id);
        if (existente.isEmpty()) {
            return null;
        }
        Localidade localidade = existente.get();
        localidade.setNome(request.nome());
        localidade.setCidade(request.cidade());
        localidade.setEstado(request.estado());
        localidade.setEndereco(request.endereco());
        localidade.setCep(request.cep());
        if (request.ativo() != null) {
            localidade.setAtivo(request.ativo());
        }
        Localidade atualizada = localidadeRepository.save(localidade);
        return localidadeMapper.localidadeToResponse(atualizada);
    }

    public boolean delete(UUID id) {
        if (!localidadeRepository.existsById(id)) {
            return false;
        }
        localidadeRepository.deleteById(id);
        return true;
    }
}
