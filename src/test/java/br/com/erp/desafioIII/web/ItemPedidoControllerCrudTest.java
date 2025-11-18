package br.com.erp.desafioIII.web;

import br.com.erp.desafioIII.domain.Pedido;
import br.com.erp.desafioIII.domain.Produto;
import br.com.erp.desafioIII.domain.StatusPedido;
import br.com.erp.desafioIII.domain.TipoItem;
import br.com.erp.desafioIII.repository.PedidoRepository;
import br.com.erp.desafioIII.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ItemPedidoControllerCrudTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PedidoRepository pedidoRepository;
    @Autowired
    private ProdutoRepository produtoRepository;

    private UUID pedidoId;
    private UUID produtoId;

    @BeforeEach
    void setup() {
        Produto p = new Produto();
        p.setNome("Produto");
        p.setPreco(new BigDecimal("50.00"));
        p.setTipo(TipoItem.PRODUTO);
        p.setAtivo(true);
        produtoId = produtoRepository.save(p).getId();

        Pedido pedido = new Pedido();
        pedido.setStatus(StatusPedido.ABERTO);
        pedidoId = pedidoRepository.save(pedido).getId();
    }

    @Test
    void criaListaAtualizaEDeletaItemComPaginacao() throws Exception {
        String body = "{\n" +
                "  \"produtoId\": \"" + produtoId + "\",\n" +
                "  \"quantidade\": 2\n" +
                "}";

        String location = mockMvc.perform(post("/pedidos/" + pedidoId + "/itens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get("/pedidos/" + pedidoId + "/itens?page=0&size=5"))
                .andExpect(status().isOk());

        String itemId = location != null ? location.substring(location.lastIndexOf('/') + 1) : null;

        if (itemId != null) {
            mockMvc.perform(put("/pedidos/" + pedidoId + "/itens/" + itemId + "?quantidade=3"))
                    .andExpect(status().isOk());

            mockMvc.perform(delete("/pedidos/" + pedidoId + "/itens/" + itemId))
                    .andExpect(status().isNoContent());
        }
    }
}