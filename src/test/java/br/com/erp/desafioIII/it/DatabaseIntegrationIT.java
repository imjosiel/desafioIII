package br.com.erp.desafioIII.it;

import br.com.erp.desafioIII.domain.Produto;
import br.com.erp.desafioIII.domain.TipoItem;
import br.com.erp.desafioIII.repository.ProdutoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

@SpringBootTest
@ActiveProfiles("it")
class DatabaseIntegrationIT {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Test
    void deveGravarELerProdutoNoPostgres() {
        Produto p = new Produto();
        p.setNome("Produto IT");
        p.setPreco(new BigDecimal("123.45"));
        p.setTipo(TipoItem.PRODUTO);
        p.setAtivo(true);
        Produto saved = produtoRepository.save(p);

        Produto found = produtoRepository.findById(saved.getId()).orElseThrow();
        Assertions.assertEquals(saved.getId(), found.getId());
        Assertions.assertEquals("Produto IT", found.getNome());
    }
}