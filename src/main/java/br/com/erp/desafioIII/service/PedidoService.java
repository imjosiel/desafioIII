package br.com.erp.desafioIII.service;

import br.com.erp.desafioIII.domain.*;
import br.com.erp.desafioIII.exception.BusinessException;
import br.com.erp.desafioIII.exception.NotFoundException;
import br.com.erp.desafioIII.repository.ItemPedidoRepository;
import br.com.erp.desafioIII.repository.PedidoRepository;
import br.com.erp.desafioIII.repository.ProdutoRepository;
import br.com.erp.desafioIII.web.dto.ItemPedidoRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

/**
 * Serviço de regras de negócio de Pedido.
 *
 * Responsável por:
 * - Inclusão/alteração de itens com bloqueios quando status FECHADO
 * - Cálculo de totais e aplicação de desconto somente sobre PRODUTO
 * - Validações de integridade e consistência
 */
@Service
public class PedidoService {
    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final ItemPedidoRepository itemPedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository, ProdutoRepository produtoRepository, ItemPedidoRepository itemPedidoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
    }

    /** Obtém um pedido por ID com erro 404 quando não encontrado. */
    public Pedido get(UUID id) {
        return pedidoRepository.findById(id).orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
    }

    /** Cria um novo pedido com status padrão ABERTO e total zerado. */
    public Pedido save(Pedido pedido) {
        if (pedido.getStatus() == null) {
            pedido.setStatus(StatusPedido.ABERTO);
        }
        pedido.setValorTotal(BigDecimal.ZERO);
        return pedidoRepository.save(pedido);
    }

    /** Atualiza status e desconto de um pedido e recalcula totais. */
    public Pedido update(UUID id, Pedido updated) {
        Pedido existing = get(id);
        existing.setStatus(updated.getStatus());
        if (updated.getDescontoPercentual() != null) {
            existing.setDescontoPercentual(updated.getDescontoPercentual());
        }
        recalcularTotais(existing);
        return pedidoRepository.save(existing);
    }

    /** Exclui um pedido por ID. */
    public void delete(UUID id) {
        pedidoRepository.deleteById(id);
    }

    /**
     * Adiciona item ao pedido, bloqueando quando FECHADO e impedindo produto inativo.
     */
    @Transactional
    public ItemPedido addItem(UUID pedidoId, ItemPedidoRequest request) {
        Pedido pedido = get(pedidoId);
        if (pedido.getStatus() == StatusPedido.FECHADO) {
            throw new BusinessException("Pedido fechado não permite adicionar itens");
        }
        Produto produto = produtoRepository.findById(request.getProdutoId())
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
        if (!produto.isAtivo()) {
            throw new BusinessException("Não é possível adicionar produto desativado ao pedido");
        }
        ItemPedido item = new ItemPedido();
        item.setPedido(pedido);
        item.setProduto(produto);
        item.setQuantidade(request.getQuantidade());
        item.setPrecoUnitario(produto.getPreco());
        ItemPedido saved = itemPedidoRepository.save(item);
        pedido.getItens().add(saved);
        recalcularTotais(pedido);
        pedidoRepository.save(pedido);
        return saved;
    }

    /** Atualiza quantidade de item do pedido com validações e recálculo. */
    @Transactional
    public ItemPedido updateItemQuantidade(UUID pedidoId, UUID itemId, int quantidade) {
        Pedido pedido = get(pedidoId);
        if (pedido.getStatus() == StatusPedido.FECHADO) {
            throw new BusinessException("Pedido fechado não permite alterar itens");
        }
        ItemPedido item = itemPedidoRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item não encontrado"));
        if (!item.getPedido().getId().equals(pedido.getId())) {
            throw new NotFoundException("Item não pertence ao pedido informado");
        }
        item.setQuantidade(quantidade);
        ItemPedido saved = itemPedidoRepository.save(item);
        recalcularTotais(pedido);
        pedidoRepository.save(pedido);
        return saved;
    }

    /** Obtém item de pedido garantindo vínculo com o pedido informado. */
    public ItemPedido getItem(UUID pedidoId, UUID itemId) {
        Pedido pedido = get(pedidoId);
        ItemPedido item = itemPedidoRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item não encontrado"));
        if (!item.getPedido().getId().equals(pedido.getId())) {
            throw new NotFoundException("Item não pertence ao pedido informado");
        }
        return item;
    }

    /** Aplica desconto percentual apenas quando o pedido está ABERTO. */
    @Transactional
    public Pedido aplicarDesconto(UUID pedidoId, BigDecimal percentual) {
        Pedido pedido = get(pedidoId);
        if (pedido.getStatus() == StatusPedido.FECHADO) {
            throw new BusinessException("Desconto só pode ser aplicado quando o pedido está Aberto");
        }
        pedido.setDescontoPercentual(percentual);
        recalcularTotais(pedido);
        return pedidoRepository.save(pedido);
    }

    /**
     * Recalcula totais do pedido separando PRODUTO e SERVIÇO.
     * O desconto incide somente sobre o total de PRODUTO.
     */
    public void recalcularTotais(Pedido pedido) {
        BigDecimal totalProdutos = BigDecimal.ZERO;
        BigDecimal totalServicos = BigDecimal.ZERO;
        for (ItemPedido i : pedido.getItens()) {
            BigDecimal itemTotal = i.getPrecoUnitario().multiply(BigDecimal.valueOf(i.getQuantidade()));
            if (i.getProduto().getTipo() == TipoItem.PRODUTO) {
                totalProdutos = totalProdutos.add(itemTotal);
            } else {
                totalServicos = totalServicos.add(itemTotal);
            }
        }
        BigDecimal descontoPercentual = pedido.getDescontoPercentual() == null ? BigDecimal.ZERO : pedido.getDescontoPercentual();
        BigDecimal descontoValor = BigDecimal.ZERO;
        if (descontoPercentual.compareTo(BigDecimal.ZERO) > 0) {
            descontoValor = totalProdutos.multiply(descontoPercentual).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        BigDecimal total = totalProdutos.add(totalServicos).subtract(descontoValor);
        pedido.setValorTotal(total);
    }
}