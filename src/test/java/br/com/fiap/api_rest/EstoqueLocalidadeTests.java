package br.com.fiap.api_rest;

import br.com.fiap.api_rest.dto.EstoqueRequest;
import br.com.fiap.api_rest.dto.LocalidadeRequest;
import br.com.fiap.api_rest.model.Estoque;
import br.com.fiap.api_rest.model.Localidade;
import br.com.fiap.api_rest.model.Produto;
import br.com.fiap.api_rest.repository.EstoqueRepository;
import br.com.fiap.api_rest.repository.LocalidadeRepository;
import br.com.fiap.api_rest.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class EstoqueLocalidadeTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private LocalidadeRepository localidadeRepository;

    @Autowired
    private EstoqueRepository estoqueRepository;

    @BeforeEach
    void setUp() {
        estoqueRepository.deleteAll();
        localidadeRepository.deleteAll();
        produtoRepository.deleteAll();
    }

    @Test
    void deveGarantirUnicidadeDeProdutoELocalidadeNoEstoque() {
        Produto produto = criarProduto("Teclado Mecânico", new BigDecimal("299.90"));
        Localidade localidade = criarLocalidade("CD São Paulo", "São Paulo", "SP");

        Estoque e1 = new Estoque();
        e1.setProduto(produto);
        e1.setLocalidade(localidade);
        e1.setQuantidade(10);
        estoqueRepository.saveAndFlush(e1);

        Estoque e2 = new Estoque();
        e2.setProduto(produto);
        e2.setLocalidade(localidade);
        e2.setQuantidade(20);

        assertThatThrownBy(() -> estoqueRepository.saveAndFlush(e2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveRealizarCrudDeLocalidades() throws Exception {
        LocalidadeRequest createRequest = new LocalidadeRequest(
                "Filial Campinas", "Campinas", "SP", "Av. Brasil, 100", "13010-000", true
        );

        String createdJson = mockMvc.perform(post("/localidades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Filial Campinas"))
                .andExpect(jsonPath("$.cidade").value("Campinas"))
                .andExpect(jsonPath("$.estado").value("SP"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = jsonMapper.readTree(createdJson).get("id").asString();

        mockMvc.perform(get("/localidades/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Filial Campinas"));

        mockMvc.perform(get("/localidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Filial Campinas"));

        LocalidadeRequest updateRequest = new LocalidadeRequest(
                "CD Campinas", "Campinas", "SP", "Av. Brasil, 200", "13010-000", false
        );

        mockMvc.perform(put("/localidades/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("CD Campinas"))
                .andExpect(jsonPath("$.ativo").value(false));

        mockMvc.perform(delete("/localidades/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/localidades/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveGerenciarEstoquePorProdutoELocalidade() throws Exception {
        Produto produto = criarProduto("Monitor 27\"", new BigDecimal("1499.00"));
        Localidade sp = criarLocalidade("CD São Paulo", "São Paulo", "SP");
        Localidade rj = criarLocalidade("CD Rio", "Rio de Janeiro", "RJ");

        EstoqueRequest reqSp = new EstoqueRequest(produto.getId(), sp.getId(), 15);
        mockMvc.perform(post("/estoques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(reqSp)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.produtoId").value(produto.getId().toString()))
                .andExpect(jsonPath("$.localidadeId").value(sp.getId().toString()))
                .andExpect(jsonPath("$.quantidade").value(15));

        EstoqueRequest reqRj = new EstoqueRequest(produto.getId(), rj.getId(), 8);
        mockMvc.perform(post("/estoques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(reqRj)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantidade").value(8));

        // POST novamente no mesmo par deve ajustar (upsert) sem duplicar
        EstoqueRequest ajusteSp = new EstoqueRequest(produto.getId(), sp.getId(), 25);
        mockMvc.perform(post("/estoques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(ajusteSp)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantidade").value(25));

        assertThat(estoqueRepository.findByProdutoId(produto.getId())).hasSize(2);

        // GET /estoques/produto/{id}
        mockMvc.perform(get("/estoques/produto/{id}", produto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // GET /estoques/localidade/{id}
        mockMvc.perform(get("/estoques/localidade/{id}", sp.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].quantidade").value(25));

        // PUT /estoques atualiza quantidade
        EstoqueRequest putReq = new EstoqueRequest(produto.getId(), sp.getId(), 40);
        mockMvc.perform(put("/estoques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(putReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(40));

        // Validação @Min(0) rejeita quantidade negativa
        EstoqueRequest negativo = new EstoqueRequest(produto.getId(), sp.getId(), -1);
        mockMvc.perform(post("/estoques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(negativo)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.quantidade").exists());

        // Produto inexistente retorna 404
        mockMvc.perform(get("/estoques/produto/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void devePermitirExcluirProdutoELocalidadeComEstoquesAssociados() throws Exception {
        Produto produto1 = criarProduto("Mouse", new BigDecimal("99.90"));
        Produto produto2 = criarProduto("Headset", new BigDecimal("199.90"));
        Localidade sp = criarLocalidade("CD São Paulo", "São Paulo", "SP");

        mockMvc.perform(post("/estoques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new EstoqueRequest(produto1.getId(), sp.getId(), 5))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/estoques")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new EstoqueRequest(produto2.getId(), sp.getId(), 3))))
                .andExpect(status().isCreated());

        // Atualizar Produto via PUT /produtos não deve apagar estoques associados
        produto1.setNome("Mouse Gamer");
        mockMvc.perform(put("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(produto1)))
                .andExpect(status().isCreated());
        assertThat(estoqueRepository.findByProdutoId(produto1.getId())).hasSize(1);

        mockMvc.perform(delete("/produtos/{id}", produto1.getId()))
                .andExpect(status().isOk());
        assertThat(estoqueRepository.findByProdutoId(produto1.getId())).isEmpty();

        mockMvc.perform(delete("/localidades/{id}", sp.getId()))
                .andExpect(status().isNoContent());
        assertThat(estoqueRepository.findByLocalidadeId(sp.getId())).isEmpty();
    }

    private Produto criarProduto(String nome, BigDecimal preco) {
        Produto produto = new Produto();
        produto.setNome(nome);
        produto.setPreco(preco);
        return produtoRepository.save(produto);
    }

    private Localidade criarLocalidade(String nome, String cidade, String estado) {
        Localidade localidade = new Localidade();
        localidade.setNome(nome);
        localidade.setCidade(cidade);
        localidade.setEstado(estado);
        return localidadeRepository.save(localidade);
    }
}
