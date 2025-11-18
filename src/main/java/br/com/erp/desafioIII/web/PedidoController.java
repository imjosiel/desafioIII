package br.com.erp.desafioIII.web;

import br.com.erp.desafioIII.domain.Pedido;
import br.com.erp.desafioIII.domain.StatusPedido;
import br.com.erp.desafioIII.exception.NotFoundException;
import br.com.erp.desafioIII.repository.PedidoRepository;
import br.com.erp.desafioIII.service.PedidoService;
import br.com.erp.desafioIII.web.dto.DescontoRequest;
import com.querydsl.core.BooleanBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


/**
 * Controller REST para gerenciar Pedidos.
 *
 * Permite CRUD, aplicação de desconto e listagem com filtros.
 */
@RestController
@RequestMapping("/pedidos")
@Validated
public class PedidoController {
    private final PedidoRepository pedidoRepository;
    private final PedidoService pedidoService;

    public PedidoController(PedidoRepository pedidoRepository, PedidoService pedidoService) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoService = pedidoService;
    }

    /**
     * Cria um pedido com status padrão ABERTO.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido create(@RequestBody @Validated Pedido body) {
        return pedidoService.save(body);
    }

    /**
     * Obtém um pedido por ID.
     */
    @GetMapping("/{id}")
    public Pedido get(@PathVariable UUID id) {
        return pedidoService.get(id);
    }

    /**
     * Atualiza dados do pedido (status e desconto).
     */
    @PutMapping("/{id}")
    public Pedido update(@PathVariable UUID id, @RequestBody @Validated Pedido body) {
        return pedidoService.update(id, body);
    }

    /**
     * Exclui um pedido.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        pedidoService.delete(id);
    }

    /**
     * Aplica desconto percentual sobre o total de itens do tipo PRODUTO.
     * Permitido apenas quando o pedido está ABERTO.
     */
    @PutMapping("/{id}/desconto")
    public Pedido aplicarDesconto(@PathVariable UUID id, @RequestBody @Validated DescontoRequest request) {
        return pedidoService.aplicarDesconto(id, request.getPercentual());
    }

    /**
     * Lista pedidos com paginação e filtros opcionais (status, período e valores).
     */
    @GetMapping
    public Page<Pedido> list(
            @RequestParam(required = false) StatusPedido status,
            @RequestParam(required = false) Instant dataInicio,
            @RequestParam(required = false) Instant dataFim,
            @RequestParam(required = false) BigDecimal valorMin,
            @RequestParam(required = false) BigDecimal valorMax,
            Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();
        if (status != null) {
            builder.and(br.com.erp.desafioIII.domain.QPedido.pedido.status.eq(status));
        }
        if (dataInicio != null) {
            builder.and(br.com.erp.desafioIII.domain.QPedido.pedido.dataCriacao.goe(dataInicio));
        }
        if (dataFim != null) {
            builder.and(br.com.erp.desafioIII.domain.QPedido.pedido.dataCriacao.loe(dataFim));
        }
        if (valorMin != null) {
            builder.and(br.com.erp.desafioIII.domain.QPedido.pedido.valorTotal.goe(valorMin));
        }
        if (valorMax != null) {
            builder.and(br.com.erp.desafioIII.domain.QPedido.pedido.valorTotal.loe(valorMax));
        }
        return pedidoRepository.findAll(builder, pageable);
    }
}