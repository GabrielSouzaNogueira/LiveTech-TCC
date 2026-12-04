package by.gabriel.gerenciadorEstoque.Repository.Relatorio;

import by.gabriel.gerenciadorEstoque.Api.DTO.Relatorio.Produtos.RelatorioEstoqueProduto;
import by.gabriel.gerenciadorEstoque.Model.Produto.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RelatorioProdutoRepository extends JpaRepository<Produto, Long> {

    @Query(value = """
    SELECT 
        pd.prod_id     AS prod_id,
        pd.nome        AS nome,
        pd.cod_barra   AS cod_barra,
        pd.marca       AS marca,
        pd.preco_custo AS preco_custo,
        pd.preco_venda AS preco_venda,
        pd.quantidade  AS quantidade,
        mv.data_hora   AS data_cadastro,
        pd.prod_status AS status
    FROM produto pd
    LEFT JOIN movimentacao mv 
        ON pd.prod_id = mv.registro_int_id
       AND mv.acao = 'CRIACAO'
       AND mv.tipo_entidade = 'PRODUTO'
    WHERE pd.prod_status = 'ATIVO'
    ORDER BY mv.data_hora DESC
    """, nativeQuery = true)
    List<RelatorioEstoqueProduto> buscarRelatorioProdutosAtivos();




}
