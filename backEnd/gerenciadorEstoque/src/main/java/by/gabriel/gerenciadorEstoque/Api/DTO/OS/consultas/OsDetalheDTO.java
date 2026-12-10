package by.gabriel.gerenciadorEstoque.Api.DTO.OS.consultas;

import by.gabriel.gerenciadorEstoque.Enum.OS.OsStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OsDetalheDTO(
        Long id,
        Long clienteId,
        String nomeCliente,
        Long equipamentoId,
        String equipamentoModelo,
        String equipamentoNumeroSerie,
        String defeitoRelatado,
        BigDecimal desconto,
        LocalDateTime dataPrevisao,
        OsStatus status,
        List<ItemProdutoDetalheDTO> itensProduto,
        List<ItemServicoDetalheDTO> itensServico
) {
    public record ItemProdutoDetalheDTO(
            Long produtoId,
            String nomeProduto,
            Integer quantidade,
            BigDecimal precoUnitario
    ) {}

    public record ItemServicoDetalheDTO(
            Long servicoId,
            String descServico,
            Integer quantidade,
            BigDecimal precoUnitario
    ) {}
}