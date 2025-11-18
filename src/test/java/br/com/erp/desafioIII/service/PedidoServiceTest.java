package br.com.erp.desafioIII.service;

import br.com.erp.desafioIII.domain.*;
import br.com.erp.desafioIII.exception.BusinessException;
import br.com.erp.desafioIII.repository.ItemPedidoRepository;
import br.com.erp.desafioIII.repository.PedidoRepository;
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
class PedidoServiceTest {

    @Autowired
    private PedidoService pedidoService;
    @Autowired
    private ProdutoRepository produtoRepository;
    @Autowired
    private PedidoRepository pedidoRepository;
    @Autowired
    private ItemPedidoRepository itemPedidoRepository;

    @Test
    void aplicaDescontoSomenteEmProdutos() {
        Produto prod = new Produto();
        prod.setNome("Notebook");
        prod.setPreco(new BigDecimal("3000.00"));
        prod.setTipo(TipoItem.PRODUTO);
        prod.setAtivo(true);
        prod = produtoRepository.save(prod);

        Produto serv = new Produto();
        serv.setNome("Instalação");
        serv.setPreco(new BigDecimal("200.00"));
        serv.setTipo(TipoItem.SERVICO);
        serv.setAtivo(true);
        serv = produtoRepository.save(serv);

        Pedido pedido = pedidoService.save(new Pedido());

        ItemPedidoRequest r1 = new ItemPedidoRequest();
        r1.setProdutoId(prod.getId());
        r1.setQuantidade(1);
        pedidoService.addItem(pedido.getId(), r1);

        ItemPedidoRequest r2 = new ItemPedidoRequest();
        r2.setProdutoId(serv.getId());
        r2.setQuantidade(1);
        pedidoService.addItem(pedido.getId(), r2);

        pedido = pedidoService.aplicarDesconto(pedido.getId(), new BigDecimal("10"));

        Assertions.assertEquals(new BigDecimal("3200.00"), pedido.getValorTotal());
    }

    @Test
    void bloqueiaDescontoQuandoFechado() {
        Pedido pedido = pedidoService.save(new Pedido());
        pedido.setStatus(StatusPedido.FECHADO);
        pedidoRepository.save(pedido);
        Assertions.assertThrows(BusinessException.class,
                () -> pedidoService.aplicarDesconto(pedido.getId(), new BigDecimal("10")));
    }

    @Test
    void naoPermiteAdicionarProdutoDesativado() {
        Produto prod = new Produto();
        prod.setNome("Mouse");
        prod.setPreco(new BigDecimal("100.00"));
        prod.setTipo(TipoItem.PRODUTO);
        prod.setAtivo(false);
        prod = produtoRepository.save(prod);

        Pedido pedido = pedidoService.save(new Pedido());
        ItemPedidoRequest r1 = new ItemPedidoRequest();
        r1.setProdutoId(prod.getId());
        r1.setQuantidade(1);

        Assertions.assertThrows(BusinessException.class, () -> pedidoService.addItem(pedido.getId(), r1));
    }
}