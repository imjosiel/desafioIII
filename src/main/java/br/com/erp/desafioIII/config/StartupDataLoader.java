package br.com.erp.desafioIII.config;

import br.com.erp.desafioIII.domain.*;
import br.com.erp.desafioIII.repository.PedidoRepository;
import br.com.erp.desafioIII.repository.ProdutoRepository;
import br.com.erp.desafioIII.service.PedidoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@Configuration
public class StartupDataLoader {

    @Value("${app.seed:true}")
    private boolean seed;

    @Bean
    CommandLineRunner loadInitialData(ProdutoRepository produtoRepository, PedidoRepository pedidoRepository, PedidoService pedidoService) {
        return args -> {
            if (!seed) return;

            Produto p1 = produtoRepository.findByNome("Notebook 16GB").orElseGet(() -> {
                Produto p = new Produto();
                p.setNome("Notebook 16GB");
                p.setDescricao("Notebook para desenvolvimento");
                p.setPreco(new BigDecimal("3500.00"));
                p.setTipo(TipoItem.PRODUTO);
                p.setAtivo(true);
                return produtoRepository.save(p);
            });

            Produto p2 = produtoRepository.findByNome("Mouse Gamer").orElseGet(() -> {
                Produto p = new Produto();
                p.setNome("Mouse Gamer");
                p.setDescricao("Mouse com DPI ajustável");
                p.setPreco(new BigDecimal("150.00"));
                p.setTipo(TipoItem.PRODUTO);
                p.setAtivo(true);
                return produtoRepository.save(p);
            });

            Produto p3 = produtoRepository.findByNome("Cabo HDMI").orElseGet(() -> {
                Produto p = new Produto();
                p.setNome("Cabo HDMI");
                p.setDescricao("Cabo 2m");
                p.setPreco(new BigDecimal("50.00"));
                p.setTipo(TipoItem.PRODUTO);
                p.setAtivo(false);
                return produtoRepository.save(p);
            });

            Produto s1 = produtoRepository.findByNome("Instalação").orElseGet(() -> {
                Produto p = new Produto();
                p.setNome("Instalação");
                p.setDescricao("Serviço de instalação e configuração");
                p.setPreco(new BigDecimal("200.00"));
                p.setTipo(TipoItem.SERVICO);
                p.setAtivo(true);
                return produtoRepository.save(p);
            });

            Produto s2 = produtoRepository.findByNome("Suporte Técnico").orElseGet(() -> {
                Produto p = new Produto();
                p.setNome("Suporte Técnico");
                p.setDescricao("Atendimento remoto");
                p.setPreco(new BigDecimal("120.00"));
                p.setTipo(TipoItem.SERVICO);
                p.setAtivo(true);
                return produtoRepository.save(p);
            });

            if (pedidoRepository.count() == 0) {
                Pedido pedidoA = new Pedido();
                pedidoA.setStatus(StatusPedido.ABERTO);
                pedidoA = pedidoRepository.save(pedidoA);

                br.com.erp.desafioIII.web.dto.ItemPedidoRequest a1 = new br.com.erp.desafioIII.web.dto.ItemPedidoRequest();
                a1.setProdutoId(p1.getId());
                a1.setQuantidade(2);
                pedidoService.addItem(pedidoA.getId(), a1);

                br.com.erp.desafioIII.web.dto.ItemPedidoRequest a2 = new br.com.erp.desafioIII.web.dto.ItemPedidoRequest();
                a2.setProdutoId(s1.getId());
                a2.setQuantidade(1);
                pedidoService.addItem(pedidoA.getId(), a2);

                pedidoService.aplicarDesconto(pedidoA.getId(), new BigDecimal("10"));

                Pedido pedidoB = new Pedido();
                pedidoB.setStatus(StatusPedido.ABERTO);
                pedidoB = pedidoRepository.save(pedidoB);

                br.com.erp.desafioIII.web.dto.ItemPedidoRequest b1 = new br.com.erp.desafioIII.web.dto.ItemPedidoRequest();
                b1.setProdutoId(p2.getId());
                b1.setQuantidade(1);
                pedidoService.addItem(pedidoB.getId(), b1);

                br.com.erp.desafioIII.web.dto.ItemPedidoRequest b2 = new br.com.erp.desafioIII.web.dto.ItemPedidoRequest();
                b2.setProdutoId(s2.getId());
                b2.setQuantidade(1);
                pedidoService.addItem(pedidoB.getId(), b2);

                pedidoB.setStatus(StatusPedido.FECHADO);
                pedidoRepository.save(pedidoB);
            }
        };
    }
}