package by.gabriel.gerenciadorEstoque.Services;

import by.gabriel.gerenciadorEstoque.Api.DTO.OS.OsDTO;
import by.gabriel.gerenciadorEstoque.Api.DTO.OS.consultas.OsDetalheDTO;
import by.gabriel.gerenciadorEstoque.Api.DTO.OS.consultas.OsListDTO;
import by.gabriel.gerenciadorEstoque.Enum.Movimentacao.AcaoMovimentacao;
import by.gabriel.gerenciadorEstoque.Enum.Movimentacao.TipoEntidade;
import by.gabriel.gerenciadorEstoque.Enum.OS.OsStatus;
import by.gabriel.gerenciadorEstoque.Exception.Cliente.ClienteNaoEncontrado;
import by.gabriel.gerenciadorEstoque.Exception.Equipamento.EquipamentoNaoEncontrado;
import by.gabriel.gerenciadorEstoque.Exception.Os.DescontoInvalidoException;
import by.gabriel.gerenciadorEstoque.Exception.Os.OsNaoEncontradoException;
import by.gabriel.gerenciadorEstoque.Exception.Os.OsStatusInvalido;
import by.gabriel.gerenciadorEstoque.Exception.Produto.ProdNotFoundException;
import by.gabriel.gerenciadorEstoque.Exception.Servico.ServicoNaoEncontradoException;
import by.gabriel.gerenciadorEstoque.Exception.Usuario.UserNameNotNullException;
import by.gabriel.gerenciadorEstoque.Exception.Usuario.UserNotFoundException;
import by.gabriel.gerenciadorEstoque.Model.Cliente.Cliente;
import by.gabriel.gerenciadorEstoque.Model.Equipamento.Equipamento;
import by.gabriel.gerenciadorEstoque.Model.Movimentacao.Movimentacao;
import by.gabriel.gerenciadorEstoque.Model.OS.ItensOsProduto;
import by.gabriel.gerenciadorEstoque.Model.OS.ItensOsServico;
import by.gabriel.gerenciadorEstoque.Model.OS.OrdemServico;
import by.gabriel.gerenciadorEstoque.Model.Produto.Produto;
import by.gabriel.gerenciadorEstoque.Model.Servicos.Servicos;
import by.gabriel.gerenciadorEstoque.Model.Usuario.Usuario;
import by.gabriel.gerenciadorEstoque.Repository.Cliente.ClienteRepository;
import by.gabriel.gerenciadorEstoque.Repository.Equipamento.EquipamentoRepository;
import by.gabriel.gerenciadorEstoque.Repository.Movimentacao.MovimentacaoRepository;
import by.gabriel.gerenciadorEstoque.Repository.OS.OrdemServicoRepository;
import by.gabriel.gerenciadorEstoque.Repository.Produto.ProdutoRepository;
import by.gabriel.gerenciadorEstoque.Repository.Servicos.ServicosRepository;
import by.gabriel.gerenciadorEstoque.Repository.Usuario.UserRepository;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OsService {

    private final OrdemServicoRepository osRepository;
    private final ClienteRepository clienteRepository;
    private final UserRepository usuarioRepository;
    private final ProdutoRepository produtoRepository;
    private final ServicosRepository servicosRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public OsService(OrdemServicoRepository osRepository, ClienteRepository clienteRepository,
                     UserRepository usuarioRepository, ProdutoRepository produtoRepository,
                     ServicosRepository servicosRepository,EquipamentoRepository equipamentoRepository,MovimentacaoRepository movimentacaoRepository) {
        this.osRepository = osRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.produtoRepository = produtoRepository;
        this.servicosRepository = servicosRepository;
        this.equipamentoRepository = equipamentoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    // --- CRIAÇÃO ---
    @Transactional
    public OrdemServico criarOs(OsDTO dto, String usuarioLogado) {
        Cliente cliente = clienteRepository.findById(dto.clienteId())
                .orElseThrow(() -> new ClienteNaoEncontrado("Cliente não encontrado!"));

        Usuario usuario = usuarioRepository.findByNomeIgnoreCase(usuarioLogado)
                .orElseThrow(() -> new UserNameNotNullException("Usuário logado não encontrado"));

        Equipamento equipamento = equipamentoRepository.findById(dto.equipamentoId())
                .orElseThrow(() -> new EquipamentoNaoEncontrado("Equipamento não encontrado"));

        OrdemServico os = new OrdemServico();
        os.setCliente(cliente);
        os.setUsuario(usuario);
        os.setEquipamento(equipamento);
        os.setObservacoes(dto.defeitoRelatado());
        os.setDataAbertura(LocalDateTime.now());
        os.setDataPrevisao(dto.dataPrevisao());
        os.setStatus(OsStatus.ABERTA);

        BigDecimal totalProdutos = BigDecimal.ZERO;
        BigDecimal totalServicos = BigDecimal.ZERO;

        if (dto.itensProduto() != null && !dto.itensProduto().isEmpty()) {
            for (var itemProdDto : dto.itensProduto()) {
                Produto produto = produtoRepository.findById(itemProdDto.produtoId())
                        .orElseThrow(() -> new ProdNotFoundException("Produto não encontrado!"));

                ItensOsProduto itemProduto = new ItensOsProduto();
                itemProduto.setOs(os);
                itemProduto.setProduto(produto);
                itemProduto.setQuantidade(itemProdDto.quantidade());
                itemProduto.setPrecoUnitario(produto.getPrecoVenda());

                os.getItensProduto().add(itemProduto);

                BigDecimal subtotalProd = produto.getPrecoVenda().multiply(BigDecimal.valueOf(itemProdDto.quantidade()));
                totalProdutos = totalProdutos.add(subtotalProd);
            }
        }

        if (dto.itensServico() != null && !dto.itensServico().isEmpty()) {
            for (var itemServDto : dto.itensServico()) {
                Servicos servico = servicosRepository.findById(itemServDto.servicoId())
                        .orElseThrow(() -> new ServicoNaoEncontradoException("Serviço não encontrado!"));

                ItensOsServico itemServico = new ItensOsServico();
                itemServico.setOs(os);
                itemServico.setServico(servico);
                itemServico.setQuantidade(itemServDto.quantidade());
                itemServico.setPrecoUnitario(servico.getPrecoServico());

                os.getItensServico().add(itemServico);

                BigDecimal subtotalServ = servico.getPrecoServico().multiply(BigDecimal.valueOf(itemServDto.quantidade()));
                totalServicos = totalServicos.add(subtotalServ);
            }
        }

        BigDecimal subtotal = totalProdutos.add(totalServicos);
        BigDecimal descontoFinal = dto.desconto() != null ? dto.desconto() : BigDecimal.ZERO;

        if (descontoFinal.compareTo(BigDecimal.ZERO) < 0) {
            throw new DescontoInvalidoException("O desconto não pode ser negativo.");
        }

        if (descontoFinal.compareTo(subtotal) > 0) {
            throw new DescontoInvalidoException("O desconto não pode ser maior que o valor total dos itens (R$ " + subtotal + ").");
        }

        os.setDesconto(descontoFinal);
        os.setValorTotalProdutos(totalProdutos);
        os.setValorTotalServicos(totalServicos);
        os.setValorTotalGeral(subtotal.subtract(descontoFinal));

        return osRepository.save(os);
    }

    // --- LISTAGEM E BUSCA ---
    public List<OsListDTO> listarTodas() {
        return osRepository.filtrarOS(null, null, null, null, null, null);
    }

    @Transactional(readOnly = true)
    public OrdemServico buscarPorId(Long id) {
        return osRepository.findById(id)
                .orElseThrow(() -> new OsNaoEncontradoException("Ordem de Serviço não encontrada!"));
    }

    // --- ATUALIZAÇÃO ---
    @Transactional
    public OrdemServico atualizarOs(Long id, OsDTO dto, String usuarioLogado) {
        OrdemServico os = buscarPorId(id);

        Usuario userLogado = usuarioRepository.findByNomeIgnoreCase(usuarioLogado)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        if (os.getStatus() == OsStatus.FINALIZADA || os.getStatus() == OsStatus.CANCELADA) {
            throw new OsStatusInvalido("Não é possível alterar os dados de uma Ordem de Serviço finalizada ou cancelada.");
        }

        if (dto.clienteId() != null) {
            Cliente novoCliente = clienteRepository.findById(dto.clienteId())
                    .orElseThrow(() -> new ClienteNaoEncontrado("Cliente não encontrado!"));
            os.setCliente(novoCliente);
        }

        if (dto.equipamentoId() != null) {
            Equipamento equipamento = equipamentoRepository.findById(dto.equipamentoId())
                    .orElseThrow(() -> new EquipamentoNaoEncontrado("Equipamento não encontrado com este ID ou Inativado"));
            os.setEquipamento(equipamento);
        }

        if (dto.defeitoRelatado() != null) {
            os.setObservacoes(dto.defeitoRelatado());
        }
        if (dto.dataPrevisao() != null) {
            os.setDataPrevisao(dto.dataPrevisao());
        }
        if (dto.desconto() != null) {
            os.setDesconto(dto.desconto());
        }

        if (dto.itensProduto() != null) {
            os.getItensProduto().clear();
            BigDecimal totalProdutos = BigDecimal.ZERO;

            for (var itemProdDto : dto.itensProduto()) {
                Produto produto = produtoRepository.findById(itemProdDto.produtoId())
                        .orElseThrow(() -> new ProdNotFoundException("Produto não encontrado!"));

                ItensOsProduto itemProduto = new ItensOsProduto();
                itemProduto.setOs(os);
                itemProduto.setProduto(produto);
                itemProduto.setQuantidade(itemProdDto.quantidade());
                itemProduto.setPrecoUnitario(produto.getPrecoVenda());

                os.getItensProduto().add(itemProduto);

                BigDecimal subtotalProd = produto.getPrecoVenda().multiply(BigDecimal.valueOf(itemProdDto.quantidade()));
                totalProdutos = totalProdutos.add(subtotalProd);
            }
            os.setValorTotalProdutos(totalProdutos);
        }

        if (dto.itensServico() != null) {
            os.getItensServico().clear();
            BigDecimal totalServicos = BigDecimal.ZERO;

            for (var itemServDto : dto.itensServico()) {
                Servicos servico = servicosRepository.findById(itemServDto.servicoId())
                        .orElseThrow(() -> new ServicoNaoEncontradoException("Serviço não encontrado!"));

                ItensOsServico itemServico = new ItensOsServico();
                itemServico.setOs(os);
                itemServico.setServico(servico);
                itemServico.setQuantidade(itemServDto.quantidade());
                itemServico.setPrecoUnitario(servico.getPrecoServico());

                os.getItensServico().add(itemServico);

                BigDecimal subtotalServ = servico.getPrecoServico().multiply(BigDecimal.valueOf(itemServDto.quantidade()));
                totalServicos = totalServicos.add(subtotalServ);
            }
            os.setValorTotalServicos(totalServicos);
        }

        BigDecimal totalProd = os.getValorTotalProdutos() != null ? os.getValorTotalProdutos() : BigDecimal.ZERO;
        BigDecimal totalServ = os.getValorTotalServicos() != null ? os.getValorTotalServicos() : BigDecimal.ZERO;
        BigDecimal subtotal = totalProd.add(totalServ);
        BigDecimal desc = os.getDesconto() != null ? os.getDesconto() : BigDecimal.ZERO;

        if (desc.compareTo(BigDecimal.ZERO) < 0) {
            throw new DescontoInvalidoException("O desconto não pode ser negativo.");
        }

        if (desc.compareTo(subtotal) > 0) {
            throw new DescontoInvalidoException("O desconto não pode ser maior que o valor total dos itens (R$ " + subtotal + ").");
        }

        os.setValorTotalGeral(subtotal.subtract(desc));

        Movimentacao movimentacao = new Movimentacao(
                AcaoMovimentacao.ATUALIZACAO,
                TipoEntidade.OS,
                null,
                os.getId(),
                "OS de: " + os.getCliente().getNome(),
                "NENHUM",
                userLogado
        );
        movimentacaoRepository.save(movimentacao);

        return osRepository.save(os);
    }

    // --- FINALIZAÇÃO ---
    @Transactional
    public OrdemServico finalizarOs(Long id, String usuarioLogado) {

        Usuario userLogado = usuarioRepository.findByNomeIgnoreCase(usuarioLogado)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        OrdemServico os = buscarPorId(id);

        if (os.getStatus() == OsStatus.FINALIZADA) {
            throw new OsStatusInvalido("A Ordem de Serviço já se encontra finalizada.");
        }
        if (os.getStatus() == OsStatus.CANCELADA) {
            throw new OsStatusInvalido("Não é possível finalizar uma Ordem de Serviço cancelada.");
        }

        os.setStatus(OsStatus.FINALIZADA);
        os.setDataFinalizacao(LocalDateTime.now());
        Hibernate.initialize(os.getEquipamento());

        Movimentacao movimentacao = new Movimentacao(
                AcaoMovimentacao.FINALIZACAO,
                TipoEntidade.OS,
                null,
                os.getId(),
                "OS de: " + os.getCliente().getNome(),
                "NENHUM",
                userLogado
        );
        movimentacaoRepository.save(movimentacao);

        return osRepository.save(os);
    }

    // --- DELEÇÃO ---
    @Transactional
    public void deletarOs(Long id, String usuarioLogado) {
        OrdemServico os = buscarPorId(id);

        Usuario userLogado = usuarioRepository.findByNomeIgnoreCase(usuarioLogado).orElseThrow(() -> new UserNotFoundException("Usuario não encontrado"));

        if (os.getStatus() == OsStatus.FINALIZADA) {
            throw new OsStatusInvalido("Não é possível excluir uma OS que já foi Finalizada.");
        }

        Movimentacao movimentacao = new Movimentacao(
                AcaoMovimentacao.CANCELAMENTO,
                TipoEntidade.OS,
                null,
                os.getId(),
                "OS de: " + os.getCliente().getNome(),
                "NENHUM",
                userLogado
        );
        movimentacaoRepository.save(movimentacao);

        osRepository.delete(os);
    }

    @Transactional(readOnly = true)
    public OsDetalheDTO buscarDetalhesPorId(Long id) {
        OrdemServico os = buscarPorId(id);

        String nomeCliente = os.getCliente().getNome()
                + (os.getCliente().getSobrenome() != null ? " " + os.getCliente().getSobrenome() : "");

        List<OsDetalheDTO.ItemProdutoDetalheDTO> produtos = os.getItensProduto().stream()
                .map(item -> new OsDetalheDTO.ItemProdutoDetalheDTO(
                        item.getProduto().getProdId(),
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        item.getPrecoUnitario()
                ))
                .toList();

        List<OsDetalheDTO.ItemServicoDetalheDTO> servicos = os.getItensServico().stream()
                .map(item -> new OsDetalheDTO.ItemServicoDetalheDTO(
                        item.getServico().getServicosId(),
                        item.getServico().getDescServico(),
                        item.getQuantidade(),
                        item.getPrecoUnitario()
                ))
                .toList();

        return new OsDetalheDTO(
                os.getId(),
                os.getCliente().getId(),
                nomeCliente.trim(),
                os.getEquipamento().getId(),
                os.getEquipamento().getModelo(),
                os.getEquipamento().getNumeroSerie(),
                os.getObservacoes(),
                os.getDesconto() != null ? os.getDesconto() : BigDecimal.ZERO,
                os.getDataPrevisao(),
                os.getStatus(),
                produtos,
                servicos
        );
    }
}