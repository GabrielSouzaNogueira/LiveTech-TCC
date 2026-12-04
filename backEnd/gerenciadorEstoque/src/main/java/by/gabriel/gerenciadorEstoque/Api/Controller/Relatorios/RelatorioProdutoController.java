package by.gabriel.gerenciadorEstoque.Api.Controller.Relatorios;

import by.gabriel.gerenciadorEstoque.Api.DTO.Relatorio.Produtos.RelatorioEstoqueProduto;
import by.gabriel.gerenciadorEstoque.Services.Relatorios.RelatorioProdutoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/relatorio")
public class RelatorioProdutoController {

    private final RelatorioProdutoService relatorioProdutoService;

    public RelatorioProdutoController(RelatorioProdutoService relatorioProdutoService) {
        this.relatorioProdutoService = relatorioProdutoService;
    }

    @GetMapping("/produto")
    public ResponseEntity<List<RelatorioEstoqueProduto>> listarRelatorioProdutos() {
        return ResponseEntity.ok(relatorioProdutoService.gerarRelatorioProdutosAtivos());
    }

}
