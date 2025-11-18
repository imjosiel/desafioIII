package br.com.erp.desafioIII.service;

import br.com.erp.desafioIII.domain.Pedido;
import br.com.erp.desafioIII.domain.Produto;
import br.com.erp.desafioIII.domain.TipoItem;
import br.com.erp.desafioIII.exception.BusinessException;
import br.com.erp.desafioIII.repository.ProdutoRepository;
import br.com.erp.desafioIII.web.dto.ItemPedidoRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

@SpringBootTest
@ActiveProfiles("test")
class ProdutoServiceTest {

    @Autowired
    private ProdutoService produtoService;
    @Autowired
    private ProdutoRepository produtoRepository;
    @Autowired
    private PedidoService pedidoService;

    @Test
    void naoPermiteExcluirProdutoAssociadoAPedido() {
        Produto prod = new Produto();
        prod.setNome("Teclado");
        prod.setPreco(new BigDecimal("150.00"));
        prod.setTipo(TipoItem.PRODUTO);
        prod.setAtivo(true);
        prod = produtoRepository.save(prod);

        Pedido pedido = pedidoService.save(new Pedido());
        ItemPedidoRequest r1 = new ItemPedidoRequest();
        r1.setProdutoId(prod.getId());
        r1.setQuantidade(1);
        pedidoService.addItem(pedido.getId(), r1);

        Produto finalProd = prod;
        Assertions.assertThrows(BusinessException.class, () -> produtoService.delete(finalProd.getId()));
    }
}