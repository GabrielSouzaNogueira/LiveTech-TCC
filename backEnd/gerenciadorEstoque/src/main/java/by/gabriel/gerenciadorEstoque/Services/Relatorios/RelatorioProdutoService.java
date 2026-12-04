package by.gabriel.gerenciadorEstoque.Services.Relatorios;

import by.gabriel.gerenciadorEstoque.Api.DTO.Relatorio.Produtos.RelatorioEstoqueProduto;
import by.gabriel.gerenciadorEstoque.Repository.Relatorio.RelatorioProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RelatorioProdutoService {

    private final RelatorioProdutoRepository relatorioProdutoRepository;

    public RelatorioProdutoService(RelatorioProdutoRepository relatorioProdutoRepository) {
        this.relatorioProdutoRepository = relatorioProdutoRepository;
    }

    @Transactional(readOnly = true)
    public List<RelatorioEstoqueProduto> gerarRelatorioProdutosAtivos() {
        return relatorioProdutoRepository.buscarRelatorioProdutosAtivos();
    }
}