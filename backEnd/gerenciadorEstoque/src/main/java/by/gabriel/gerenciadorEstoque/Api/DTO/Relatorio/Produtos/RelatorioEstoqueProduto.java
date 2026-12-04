package by.gabriel.gerenciadorEstoque.Api.DTO.Relatorio.Produtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RelatorioEstoqueProduto(

        Long prod_id,
        String nome,
        String cod_barra,
        String marca,
        BigDecimal preco_custo,
        BigDecimal preco_venda,
        Integer quantidade,
        LocalDateTime data_cadastro,
        String status

) {
}
