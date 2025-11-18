package br.com.erp.desafioIII.web;

import br.com.erp.desafioIII.domain.ItemPedido;
import br.com.erp.desafioIII.domain.Pedido;
import br.com.erp.desafioIII.exception.NotFoundException;
import br.com.erp.desafioIII.repository.ItemPedidoRepository;
import br.com.erp.desafioIII.service.PedidoService;
import br.com.erp.desafioIII.web.dto.ItemPedidoRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller REST para gerenciar itens de um pedido.
 *
 * Suporta inclusão, listagem, consulta, atualização de quantidade e remoção.
 */
@RestController
@RequestMapping("/pedidos/{pedidoId}/itens")
@Validated
public class ItemPedidoController {
    private final ItemPedidoRepository itemPedidoRepository;
    private final PedidoService pedidoService;

    public ItemPedidoController(ItemPedidoRepository itemPedidoRepository, PedidoService pedidoService) {
        this.itemPedidoRepository = itemPedidoRepository;
        this.pedidoService = pedidoService;
    }

    /**
     * Adiciona um item ao pedido informado.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemPedido create(@PathVariable UUID pedidoId, @RequestBody @Validated ItemPedidoRequest request) {
        return pedidoService.addItem(pedidoId, request);
    }

    /**
     * Lista itens do pedido com paginação.
     */
    @GetMapping
    public Page<ItemPedido> list(@PathVariable UUID pedidoId, Pageable pageable) {
        return itemPedidoRepository.findByPedido_Id(pedidoId, pageable);
    }

    /**
     * Remove um item do pedido e recalcula os totais.
     */
    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID pedidoId, @PathVariable UUID itemId) {
        Pedido p = pedidoService.get(pedidoId);
        ItemPedido item = itemPedidoRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item não encontrado"));
        if (!item.getPedido().getId().equals(p.getId())) {
            throw new NotFoundException("Item não pertence ao pedido informado");
        }
        itemPedidoRepository.delete(item);
        pedidoService.recalcularTotais(p);
    }

    /**
     * Obtém um item específico do pedido.
     */
    @GetMapping("/{itemId}")
    public ItemPedido get(@PathVariable UUID pedidoId, @PathVariable UUID itemId) {
        return pedidoService.getItem(pedidoId, itemId);
    }

    /**
     * Atualiza a quantidade de um item do pedido.
     */
    @PutMapping("/{itemId}")
    public ItemPedido updateQuantidade(@PathVariable UUID pedidoId, @PathVariable UUID itemId, @RequestParam int quantidade) {
        return pedidoService.updateItemQuantidade(pedidoId, itemId, quantidade);
    }
}