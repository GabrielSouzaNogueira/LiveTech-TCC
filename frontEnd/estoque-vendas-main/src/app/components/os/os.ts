import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';

import { AuthOS } from '../../services/auth-os';
import { AuthNotificacaoService } from '../../services/auth-notificacao';
import { 
  OsRequestDTO, OsListDTO, 
  ClienteResumoDTO, ProdutoResumoDTO, ServicoResumoDTO, EquipamentoResumoDTO 
} from '../../models/os-dto';

@Component({
  selector: 'app-os',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './os.html',
  styleUrl: './os.css'
})
export class OsComponent implements OnInit {
  abaAtiva: 'abrir' | 'gestao' = 'abrir';
  
  clientesLista: ClienteResumoDTO[] = [];
  produtosLista: ProdutoResumoDTO[] = [];
  servicosLista: ServicoResumoDTO[] = [];
  listaOS: OsListDTO[] = [];

  // Variáveis do Modal de Equipamento
  mostrarModalEquipamento: boolean = false;
  termoBuscaEquipamento: string = '';
  equipamentosPesquisa: EquipamentoResumoDTO[] = [];
  equipamentoSelecionadoNome: string = '';

  // Variáveis do Modal de Confirmação de Finalização
  mostrarModalFinalizacao: boolean = false;
  osParaFinalizar: OsListDTO | null = null;
  finalizandoOs: boolean = false;

  // Variáveis do Modal de Confirmação de Exclusão
  mostrarModalExclusao: boolean = false;
  osParaExcluir: OsListDTO | null = null;
  excluindoOs: boolean = false;

  // Variáveis do Autocomplete de Cliente
  termoBuscaCliente: string = '';
  mostrarDropdownClientes: boolean = false;

  editandoId: number | null = null;
  salvando: boolean = false;
  novaOs: OsRequestDTO = this.resetarFormulario();

  produtoSelecionadoId: number = 0;
  produtoQtd: number = 1;
  servicoSelecionadoId: number = 0;
  servicoQtd: number = 1;

  constructor(
    private osService: AuthOS,
    private authNotificacaoService: AuthNotificacaoService,
    private cdr: ChangeDetectorRef
  ) {}

  get usuarioLogado(): string {
    return localStorage.getItem('usuarioLogado') || 'Sistema';
  }

  ngOnInit(): void {
    this.carregarOS();
    this.carregarDadosParaFormulario();
  }

  carregarDadosParaFormulario() {
    this.osService.listarClientes().subscribe(res => {
      this.clientesLista = res;
      this.cdr.detectChanges();
    });
    this.osService.listarProdutos().subscribe(res => {
      this.produtosLista = res;
      this.cdr.detectChanges();
    });
    this.osService.listarServicos().subscribe(res => {
      this.servicosLista = res;
      this.cdr.detectChanges();
    });
  }

  mudarAba(aba: 'abrir' | 'gestao') {
    this.abaAtiva = aba;
    if (aba === 'gestao') {
      this.carregarOS();
    }
  }

  resetarFormulario(): OsRequestDTO {
    this.editandoId = null;
    this.equipamentoSelecionadoNome = '';
    this.termoBuscaCliente = '';
    this.mostrarDropdownClientes = false;
    this.produtoSelecionadoId = 0;
    this.produtoQtd = 1;
    this.servicoSelecionadoId = 0;
    this.servicoQtd = 1;
    return {
      clienteId: 0,
      equipamentoId: 0,
      defeitoRelatado: '',
      desconto: 0,
      dataPrevisao: '',
      itensProduto: [],
      itensServico: []
    };
  }

  // --- LÓGICA DO MODAL DE EQUIPAMENTO ---
  abrirModalEquipamento() {
    this.mostrarModalEquipamento = true;
    this.termoBuscaEquipamento = '';
    this.buscarEquipamentoModal(); 
  }

  fecharModalEquipamento() {
    this.mostrarModalEquipamento = false;
  }

  buscarEquipamentoModal() {
    this.osService.pesquisarEquipamentosModal(this.termoBuscaEquipamento).subscribe(res => {
      this.equipamentosPesquisa = res;
      this.cdr.detectChanges();
    });
  }

  selecionarEquipamento(eq: EquipamentoResumoDTO) {
    this.novaOs.equipamentoId = eq.id;
    this.equipamentoSelecionadoNome = `${eq.modelo} (SN: ${eq.numeroSerie})`;
    this.fecharModalEquipamento();
  }

  // --- LÓGICA DO AUTOCOMPLETE DE CLIENTE ---
  get clientesFiltrados(): ClienteResumoDTO[] {
    const termo = this.termoBuscaCliente.trim().toLowerCase();
    if (!termo) return this.clientesLista;
    return this.clientesLista.filter(c =>
      `${c.nome} ${c.sobrenome || ''}`.toLowerCase().includes(termo)
    );
  }

  onDigitarCliente() {
    this.mostrarDropdownClientes = true;
    this.novaOs.clienteId = 0;
  }

  selecionarCliente(cliente: ClienteResumoDTO) {
    this.novaOs.clienteId = cliente.id;
    this.termoBuscaCliente = `${cliente.nome} ${cliente.sobrenome || ''}`.trim();
    this.mostrarDropdownClientes = false;
  }

  fecharDropdownClientes() {
    setTimeout(() => {
      this.mostrarDropdownClientes = false;
    }, 150);
  }

  cancelarEdicao() {
    this.novaOs = this.resetarFormulario();
    this.mudarAba('gestao');
  }

  adicionarProduto() {
    if (this.produtoSelecionadoId > 0 && this.produtoQtd > 0) {
      const prodId = Number(this.produtoSelecionadoId);
      const existente = this.novaOs.itensProduto.find(i => i.produtoId === prodId);

      if (existente) {
        existente.quantidade += this.produtoQtd;
      } else {
        this.novaOs.itensProduto.push({ produtoId: prodId, quantidade: this.produtoQtd });
      }

      this.produtoSelecionadoId = 0;
      this.produtoQtd = 1;
    }
  }

  adicionarServico() {
    if (this.servicoSelecionadoId > 0 && this.servicoQtd > 0) {
      const servId = Number(this.servicoSelecionadoId);
      const existente = this.novaOs.itensServico.find(i => i.servicoId === servId);

      if (existente) {
        existente.quantidade += this.servicoQtd;
      } else {
        this.novaOs.itensServico.push({ servicoId: servId, quantidade: this.servicoQtd });
      }

      this.servicoSelecionadoId = 0;
      this.servicoQtd = 1;
    }
  }

  getNomeProduto(id: number): string { 
    return this.produtosLista.find(p => p.prodId === id || (p as any).id === id)?.nome || `Produto #${id}`; 
  }

  getNomeServico(id: number): string { 
    return this.servicosLista.find(s => s.servicosId === id || (s as any).id === id)?.descServico || `Serviço #${id}`; 
  }

  salvarOS() {
    if (this.salvando) return;

    // 1. TRAVA DE ESQUECIMENTO: Verifica se tem algo no select que não foi adicionado
    if (this.produtoSelecionadoId > 0) {
      this.authNotificacaoService.erro('Você selecionou um Produto, mas esqueceu de clicar no botão ➕ para adicionar à lista!');
      return;
    }
    if (this.servicoSelecionadoId > 0) {
      this.authNotificacaoService.erro('Você selecionou um Serviço, mas esqueceu de clicar no botão ➕ para adicionar à lista!');
      return;
    }

    // 2. Validação dos campos principais obrigatórios
    if (!this.novaOs.clienteId || !this.novaOs.equipamentoId || !this.novaOs.dataPrevisao) {
      this.authNotificacaoService.erro('Preencha os campos obrigatórios (Cliente, Equipamento e Previsão).');
      return;
    }

    // 3. REGRA DE NEGÓCIO: O Serviço é OBRIGATÓRIO (Produto é opcional)
    if (this.novaOs.itensServico.length === 0) {
      this.authNotificacaoService.erro('É obrigatório adicionar pelo menos um Serviço para salvar a Ordem de Serviço.');
      return;
    }

    // 4. REGRA DE NEGÓCIO: Desconto não pode ser negativo nem maior que o subtotal
    const desconto = Number(this.novaOs.desconto) || 0;
    if (desconto < 0) {
      this.authNotificacaoService.erro('O desconto não pode ser negativo.');
      return;
    }
    if (desconto > this.subtotalOS) {
      this.authNotificacaoService.erro('O desconto não pode ser maior que o subtotal da Ordem de Serviço.');
      return;
    }

    this.salvando = true;

    const payload = { 
      ...this.novaOs,
      desconto,
      dataPrevisao: this.novaOs.dataPrevisao.includes('T') ? this.novaOs.dataPrevisao : this.novaOs.dataPrevisao + 'T00:00:00' 
    };

    if (this.editandoId) {
      this.osService.atualizarOS(this.editandoId, payload, this.usuarioLogado).subscribe({
        next: (res) => {
          this.salvando = false;
          this.authNotificacaoService.sucesso(res?.mensagem || `OS #${this.editandoId} atualizada com sucesso!`);
          this.cancelarEdicao();
          this.cdr.detectChanges();
        },
        error: (erro: HttpErrorResponse) => {
          this.salvando = false;
          const msg = this.authNotificacaoService.extrairMensagemErro(erro, 'Erro ao atualizar a Ordem de Serviço.');
          this.authNotificacaoService.erro(msg);
          this.cdr.detectChanges();
        }
      });
    } else {
      this.osService.criarOS(payload, this.usuarioLogado).subscribe({
        next: () => {
          this.salvando = false;
          this.authNotificacaoService.sucesso('Ordem de Serviço criada com sucesso!');
          this.cancelarEdicao();
          this.cdr.detectChanges();
        },
        error: (erro: HttpErrorResponse) => {
          this.salvando = false;
          const msg = this.authNotificacaoService.extrairMensagemErro(erro, 'Erro ao criar a Ordem de Serviço.');
          this.authNotificacaoService.erro(msg);
          this.cdr.detectChanges();
        }
      });
    }
  }

  carregarOS() {
    this.osService.listarTodas().subscribe({
      next: (res) => {
        this.listaOS = res;
        this.cdr.detectChanges();
      },
      error: (erro) => console.error('Erro ao carregar OS:', erro)
    });
  }

  // --- FUNÇÃO DE ATUALIZAR (CARREGAR DADOS COMPLETOS PARA EDIÇÃO) ---
  editarOS(os: OsListDTO) {
    if (os.status === 'FINALIZADA' || os.status === 'CANCELADA') {
      this.authNotificacaoService.erro('Não é possível editar uma OS Finalizada ou Cancelada.');
      return;
    }

    this.osService.buscarDetalhesPorId(os.id).subscribe({
      next: (detalhe) => {
        this.editandoId = detalhe.id;
        this.termoBuscaCliente = detalhe.nomeCliente || os.nomeCliente;
        this.equipamentoSelecionadoNome = `${detalhe.equipamentoModelo} (SN: ${detalhe.equipamentoNumeroSerie})`;

        this.novaOs = {
          clienteId: Number(detalhe.clienteId) || 0,
          equipamentoId: Number(detalhe.equipamentoId) || 0,
          defeitoRelatado: detalhe.defeitoRelatado || '',
          desconto: detalhe.desconto || 0,
          dataPrevisao: detalhe.dataPrevisao ? detalhe.dataPrevisao.substring(0, 10) : '',
          itensProduto: Array.isArray(detalhe.itensProduto)
            ? detalhe.itensProduto.map((p: any) => ({
                produtoId: Number(p.produtoId),
                quantidade: Number(p.quantidade)
              }))
            : [],
          itensServico: Array.isArray(detalhe.itensServico)
            ? detalhe.itensServico.map((s: any) => ({
                servicoId: Number(s.servicoId),
                quantidade: Number(s.quantidade)
              }))
            : []
        };

        this.mudarAba('abrir');
        this.cdr.detectChanges();
      },
      error: (erro: HttpErrorResponse) => {
        const msg = this.authNotificacaoService.extrairMensagemErro(erro, 'Erro ao carregar os detalhes da OS para edição.');
        this.authNotificacaoService.erro(msg);
        this.cdr.detectChanges();
      }
    });
  }

  // --- FUNÇÃO DE FINALIZAR (ABERTURA E CONFIRMAÇÃO DO MODAL) ---
  abrirModalFinalizacao(os: OsListDTO) {
    if (os.status !== 'ABERTA') {
      this.authNotificacaoService.erro('Apenas Ordens de Serviço com status ABERTA podem ser finalizadas.');
      return;
    }
    this.osParaFinalizar = os;
    this.mostrarModalFinalizacao = true;
  }

  fecharModalFinalizacao() {
    if (this.finalizandoOs) return;
    this.mostrarModalFinalizacao = false;
    this.osParaFinalizar = null;
  }

  confirmarFinalizacaoOS() {
    if (!this.osParaFinalizar || this.finalizandoOs) return;

    this.finalizandoOs = true;
    const idFinalizado = this.osParaFinalizar.id;

    this.osService.finalizarOS(idFinalizado, this.usuarioLogado).subscribe({
      next: (res) => {
        this.finalizandoOs = false;
        this.mostrarModalFinalizacao = false;
        this.osParaFinalizar = null;

        if (this.editandoId === idFinalizado) {
          this.novaOs = this.resetarFormulario();
        }

        this.authNotificacaoService.sucesso(res?.mensagem || `Ordem de Serviço #${idFinalizado} finalizada com sucesso!`);
        this.carregarOS();
        this.carregarDadosParaFormulario();
        this.cdr.detectChanges();
      },
      error: (erro: HttpErrorResponse) => {
        this.finalizandoOs = false;
        const msg = this.authNotificacaoService.extrairMensagemErro(erro, 'Erro ao finalizar a Ordem de Serviço.');
        this.authNotificacaoService.erro(msg);
        this.cdr.detectChanges();
      }
    });
  }

  // --- FUNÇÃO DE EXCLUIR (ABERTURA E CONFIRMAÇÃO DO MODAL) ---
  abrirModalExclusao(os: OsListDTO) {
    if (os.status === 'FINALIZADA') {
      this.authNotificacaoService.erro('Não é possível excluir uma OS já finalizada.');
      return;
    }
    this.osParaExcluir = os;
    this.mostrarModalExclusao = true;
  }

  fecharModalExclusao() {
    if (this.excluindoOs) return;
    this.mostrarModalExclusao = false;
    this.osParaExcluir = null;
  }

  confirmarExclusaoOS() {
    if (!this.osParaExcluir || this.excluindoOs) return;

    this.excluindoOs = true;
    const idExcluido = this.osParaExcluir.id;

    this.osService.deletarOS(idExcluido, this.usuarioLogado).subscribe({
      next: () => {
        this.excluindoOs = false;
        this.mostrarModalExclusao = false;
        this.osParaExcluir = null;

        if (this.editandoId === idExcluido) {
          this.novaOs = this.resetarFormulario();
        }

        this.authNotificacaoService.sucesso(`Ordem de Serviço #${idExcluido} excluída com sucesso!`);
        this.carregarOS();
        this.cdr.detectChanges();
      },
      error: (erro: HttpErrorResponse) => {
        this.excluindoOs = false;
        const msg = this.authNotificacaoService.extrairMensagemErro(erro, 'Erro ao excluir a Ordem de Serviço.');
        this.authNotificacaoService.erro(msg);
        this.cdr.detectChanges();
      }
    });
  }

  imprimirOS(os: OsListDTO) {
    const janela = window.open('', '', 'width=800,height=600');
    if (janela) {
      const dataAtual = new Date().toLocaleDateString('pt-BR');
      const dataPrev = os.dataPrevisao ? new Date(os.dataPrevisao).toLocaleDateString('pt-BR') : 'Não informada';
      const obs = os.observacoes ? os.observacoes : 'Nenhuma observação registrada.';
      const valorTotal = os.valorTotalGeral ? os.valorTotalGeral.toFixed(2).replace('.', ',') : '0,00';

      const equipamentoPrint = os.equipamentoModelo 
        ? `${os.equipamentoModelo} (SN: ${os.equipamentoNumeroSerie})` 
        : 'Equipamento não especificado';

      const html = `
        <!DOCTYPE html>
        <html>
          <head>
            <title>Impressão - OS #${os.id}</title>
            <style>
              body { font-family: 'Arial', sans-serif; color: #333; line-height: 1.6; padding: 30px; max-width: 800px; margin: 0 auto; }
              .header { text-align: center; border-bottom: 2px solid #2563eb; padding-bottom: 15px; margin-bottom: 25px; }
              .header h1 { margin: 0; color: #2563eb; font-size: 24px; text-transform: uppercase; }
              .header p { margin: 5px 0 0 0; font-size: 14px; color: #666; }
              .section { margin-bottom: 25px; }
              .section h3 { border-bottom: 1px solid #ddd; padding-bottom: 8px; margin-bottom: 15px; color: #444; font-size: 16px; text-transform: uppercase; }
              .row { display: flex; margin-bottom: 8px; font-size: 14px; }
              .label { font-weight: bold; min-width: 150px; color: #555; }
              .value { flex: 1; }
              .total-box { background: #f8f9fa; border: 1px solid #ddd; padding: 15px; text-align: right; border-radius: 6px; margin-top: 30px; }
              .total-box span { font-size: 20px; font-weight: bold; color: #10b981; }
              .signatures { display: flex; justify-content: space-between; margin-top: 80px; }
              .signature-line { border-top: 1px solid #333; width: 45%; text-align: center; padding-top: 8px; font-size: 14px; }
              .footer { margin-top: 40px; text-align: center; font-size: 12px; color: #777; }
              
              @media print {
                body { padding: 0; }
                .total-box { -webkit-print-color-adjust: exact; background: #f8f9fa !important; }
              }
            </style>
          </head>
          <body>
            <div class="header">
              <h1>Ordem de Serviço #${os.id}</h1>
              <p>Data de Emissão: ${dataAtual}</p>
            </div>

            <div class="section">
              <h3>Dados do Cliente</h3>
              <div class="row"><div class="label">Nome:</div> <div class="value">${os.nomeCliente}</div></div>
            </div>

            <div class="section">
              <h3>Detalhes do Equipamento</h3>
              <div class="row"><div class="label">Equipamento:</div> <div class="value">${equipamentoPrint}</div></div>
              <div class="row"><div class="label">Defeito/Obs:</div> <div class="value">${obs}</div></div>
            </div>

            <div class="section">
              <h3>Informações do Serviço</h3>
              <div class="row"><div class="label">Status Atual:</div> <div class="value">${os.status}</div></div>
              <div class="row"><div class="label">Data de Previsão:</div> <div class="value">${dataPrev}</div></div>
            </div>

            <div class="total-box">
              Total Geral: <span>R$ ${valorTotal}</span>
            </div>

            <div class="signatures">
              <div class="signature-line">Assinatura do Cliente</div>
              <div class="signature-line">Assinatura do Responsável</div>
            </div>

            <div class="footer">
              <p>Documento gerado pelo sistema de Gestão e Controle.</p>
            </div>
          </body>
        </html>
      `;
      
      janela.document.write(html);
      janela.document.close();
      
      setTimeout(() => {
        janela.print();
      }, 250);
    } else {
      this.authNotificacaoService.erro('A impressão foi bloqueada pelo navegador. Permita os pop-ups para este site.');
    }
  }

  // --- LÓGICA DE CÁLCULO DE TOTAIS ---
  getPrecoProduto(id: number): number {
    const prod = this.produtosLista.find(p => p.prodId === id || (p as any).id === id);
    return prod?.precoVenda || 0;
  }

  getValorServico(id: number): number {
    const serv = this.servicosLista.find(s => s.servicosId === id || (s as any).id === id);
    return serv?.precoServico || 0;
  }

  get subtotalOS(): number {
    const totalProdutos = this.novaOs.itensProduto.reduce((acc, item) => {
      return acc + (this.getPrecoProduto(item.produtoId) * item.quantidade);
    }, 0);

    const totalServicos = this.novaOs.itensServico.reduce((acc, item) => {
      return acc + (this.getValorServico(item.servicoId) * item.quantidade);
    }, 0);

    return totalProdutos + totalServicos;
  }

  get totalGeralOS(): number {
    const desc = this.novaOs.desconto || 0;
    const total = this.subtotalOS - desc;
    return total > 0 ? total : 0; 
  }
}