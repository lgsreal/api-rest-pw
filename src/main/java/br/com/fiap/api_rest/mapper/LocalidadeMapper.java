package br.com.fiap.api_rest.mapper;

import br.com.fiap.api_rest.controller.LocalidadeController;
import br.com.fiap.api_rest.dto.LocalidadeResponse;
import br.com.fiap.api_rest.model.Localidade;
import org.springframework.hateoas.Link;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class LocalidadeMapper {
    public LocalidadeResponse localidadeToResponse(Localidade localidade) {
        Link link = linkTo(methodOn(LocalidadeController.class).readLocalidade(0)).withRel("Lista de localidades");
        return new LocalidadeResponse(
                localidade.getId(),
                localidade.getNome(),
                localidade.getCidade(),
                localidade.getEstado(),
                localidade.getEndereco(),
                localidade.getCep(),
                localidade.isAtivo(),
                link
        );
    }

    public LocalidadeResponse localidadeToListaResponse(Localidade localidade) {
        Link link = linkTo(methodOn(LocalidadeController.class).readLocalidade(localidade.getId())).withRel("Detalhes da localidade");
        return new LocalidadeResponse(
                localidade.getId(),
                localidade.getNome(),
                localidade.getCidade(),
                localidade.getEstado(),
                localidade.getEndereco(),
                localidade.getCep(),
                localidade.isAtivo(),
                link
        );
    }
}
