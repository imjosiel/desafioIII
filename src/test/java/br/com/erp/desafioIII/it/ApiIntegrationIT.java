package br.com.erp.desafioIII.it;

import br.com.erp.desafioIII.domain.Produto;
import br.com.erp.desafioIII.domain.TipoItem;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.net.URI;
import java.util.UUID;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("it")
class ApiIntegrationIT {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void produtoCrudEndToEnd() {
        Produto novo = new Produto();
        novo.setNome("Produto API IT");
        novo.setPreco(new BigDecimal("99.90"));
        novo.setTipo(TipoItem.PRODUTO);
        novo.setAtivo(true);

        ResponseEntity<Produto> created = rest.postForEntity("/produtos", novo, Produto.class);
        Assertions.assertEquals(201, created.getStatusCode().value());
        Produto body = created.getBody();
        Assertions.assertNotNull(body);
        UUID id = body.getId();
        Assertions.assertNotNull(id);

        ResponseEntity<Produto> got = rest.getForEntity("/produtos/" + id, Produto.class);
        Assertions.assertEquals(200, got.getStatusCode().value());
        Assertions.assertEquals("Produto API IT", got.getBody().getNome());

        body.setNome("Produto API IT Updated");
        ResponseEntity<Produto> updated = rest.exchange(URI.create("/produtos/" + id), HttpMethod.PUT, new HttpEntity<>(body), Produto.class);
        Assertions.assertEquals(200, updated.getStatusCode().value());
        Assertions.assertEquals("Produto API IT Updated", updated.getBody().getNome());

        ResponseEntity<Void> deleted = rest.exchange(URI.create("/produtos/" + id), HttpMethod.DELETE, HttpEntity.EMPTY, Void.class);
        Assertions.assertEquals(204, deleted.getStatusCode().value());
    }
}