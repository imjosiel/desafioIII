package br.com.erp.desafioIII.service;

import br.com.erp.desafioIII.domain.Produto;
import br.com.erp.desafioIII.exception.BusinessException;
import br.com.erp.desafioIII.exception.NotFoundException;
import br.com.erp.desafioIII.repository.ItemPedidoRepository;
import br.com.erp.desafioIII.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Serviço de Produtos/Serviços.
 *
 * Implementa regras de atualização e exclusão protegida
 * contra remoção de itens já associados a pedidos.
 */
@Service
public class ProdutoService {
    private final ProdutoRepository produtoRepository;
    private final ItemPedidoRepository itemPedidoRepository;

    public ProdutoService(ProdutoRepository produtoRepository, ItemPedidoRepository itemPedidoRepository) {
        this.produtoRepository = produtoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
    }

    /** Salva um novo produto/serviço. */
    public Produto save(Produto produto) {
        return produtoRepository.save(produto);
    }

    /** Obtém um produto por ID com erro 404 quando não encontrado. */
    public Produto get(UUID id) {
        return produtoRepository.findById(id).orElseThrow(() -> new NotFoundException("Produto não encontrado"));
    }

    /** Atualiza dados de um produto/serviço. */
    public Produto update(UUID id, Produto updated) {
        Produto existing = get(id);
        existing.setNome(updated.getNome());
        existing.setDescricao(updated.getDescricao());
        existing.setPreco(updated.getPreco());
        existing.setTipo(updated.getTipo());
        existing.setAtivo(updated.isAtivo());
        return produtoRepository.save(existing);
    }

    /**
     * Exclui um produto/serviço apenas se não houver itens de pedido associados.
     */
    public void delete(UUID id) {
        if (itemPedidoRepository.existsByProduto_Id(id)) {
            throw new BusinessException("Não é possível excluir: produto/serviço associado a pedido");
        }
        produtoRepository.deleteById(id);
    }
}