package br.com.erp.desafioIII.web;

import br.com.erp.desafioIII.domain.Pedido;
import br.com.erp.desafioIII.domain.StatusPedido;
import br.com.erp.desafioIII.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PedidoControllerDiscountBlockedTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PedidoRepository pedidoRepository;

    private UUID pedidoId;

    @BeforeEach
    void setup() {
        Pedido p = new Pedido();
        p.setStatus(StatusPedido.FECHADO);
        p = pedidoRepository.save(p);
        pedidoId = p.getId();
    }

    @Test
    void deveRetornarBadRequestAoAplicarDescontoEmPedidoFechado() throws Exception {
        String body = "{\n" +
                "  \"percentual\": 10\n" +
                "}";
        mockMvc.perform(put("/pedidos/" + pedidoId + "/desconto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }
}