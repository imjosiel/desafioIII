package br.com.erp.desafioIII.web;

import br.com.erp.desafioIII.domain.TipoItem;
import br.com.erp.desafioIII.domain.Produto;
import br.com.erp.desafioIII.exception.NotFoundException;
import br.com.erp.desafioIII.repository.ProdutoRepository;
import br.com.erp.desafioIII.service.ProdutoService;
import com.querydsl.core.BooleanBuilder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;


/**
 * Controller REST para CRUD de Produtos/Serviços.
 *
 * Expõe endpoints com paginação e filtros via QueryDSL.
 * Utiliza validação Bean Validation nas requisições.
 */
@RestController
@RequestMapping("/produtos")
@Validated
public class ProdutoController {
    private final ProdutoRepository produtoRepository;
    private final ProdutoService produtoService;

    public ProdutoController(ProdutoRepository produtoRepository, ProdutoService produtoService) {
        this.produtoRepository = produtoRepository;
        this.produtoService = produtoService;
    }

    /**
     * Cria um novo produto/serviço.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Produto create(@RequestBody @Validated Produto body) {
        return produtoService.save(body);
    }

    /**
     * Obtém um produto/serviço por ID.
     */
    @GetMapping("/{id}")
    public Produto get(@PathVariable UUID id) {
        return produtoService.get(id);
    }

    /**
     * Atualiza os dados de um produto/serviço.
     */
    @PutMapping("/{id}")
    public Produto update(@PathVariable UUID id, @RequestBody @Validated Produto body) {
        return produtoService.update(id, body);
    }

    /**
     * Remove um produto/serviço se não estiver associado a pedidos.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        produtoService.delete(id);
    }

    /**
     * Lista produtos/serviços com paginação e filtros opcionais.
     */
    @GetMapping
    public Page<Produto> list(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) TipoItem tipo,
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) BigDecimal precoMin,
            @RequestParam(required = false) BigDecimal precoMax,
            Pageable pageable) {
        BooleanBuilder builder = new BooleanBuilder();
        if (nome != null && !nome.isBlank()) {
            builder.and(br.com.erp.desafioIII.domain.QProduto.produto.nome.containsIgnoreCase(nome));
        }
        if (tipo != null) {
            builder.and(br.com.erp.desafioIII.domain.QProduto.produto.tipo.eq(tipo));
        }
        if (ativo != null) {
            builder.and(br.com.erp.desafioIII.domain.QProduto.produto.ativo.eq(ativo));
        }
        if (precoMin != null) {
            builder.and(br.com.erp.desafioIII.domain.QProduto.produto.preco.goe(precoMin));
        }
        if (precoMax != null) {
            builder.and(br.com.erp.desafioIII.domain.QProduto.produto.preco.loe(precoMax));
        }
        return produtoRepository.findAll(builder, pageable);
    }
}