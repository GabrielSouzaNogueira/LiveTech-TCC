import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthGerenciadorProduto } from '../../services/auth-gerenciador-produto';
import { AuthNotificacaoService } from '../../services/auth-notificacao';
import { SelectAllProdDTO } from '../../models/select-all-prod-dto';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-gerenciador-produto',
  templateUrl: './gerenciador-produto.html',
  styleUrl: './gerenciador-produto.css',
  imports: [CommonModule, FormsModule],
  standalone: true
})
export class GerenciadorProduto implements OnInit {
  // Variáveis para a Tabela e Filtros
  listaProdutosGeral: SelectAllProdDTO[] = [];
  listaProdutosFiltrada: SelectAllProdDTO[] = [];
  
  termoBuscaNome: string = '';
  filtroStatus: string = 'TODOS';
  carregandoLista: boolean = false;

  // Variáveis para o Modal Flutuante de Edição
  produtoEmEdicao: SelectAllProdDTO | null = null;
  modalAberto: boolean = false;
  salvando: boolean = false;

  // Variáveis para o Modal de Confirmação de Inativação
  produtoParaInativar: SelectAllProdDTO | null = null;
  modalConfirmacaoInativarAberto: boolean = false;
  inativandoProduto: boolean = false;

  constructor(
    private authProduto: AuthGerenciadorProduto,
    private authNotificacaoService: AuthNotificacaoService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.carregarProdutos();
  }

  carregarProdutos(): void {
    this.carregandoLista = true;
    this.authProduto.listarProdutos().subscribe({
      next: (dados: SelectAllProdDTO[]) => {
        this.listaProdutosGeral = dados;
        this.aplicarFiltros();
        this.carregandoLista = false;
        this.cdr.detectChanges();
      },
      error: (e: any) => {
        console.error('Erro ao buscar produtos', e);
        this.carregandoLista = false;
        this.cdr.detectChanges();
      }
    });
  }

  aplicarFiltros(): void {
    let lista = this.listaProdutosGeral;

    if (this.filtroStatus !== 'TODOS') {
      lista = lista.filter(p => p.prodStatus === this.filtroStatus);
    }

    if (this.termoBuscaNome) {
      const termo = this.termoBuscaNome.toLowerCase();
      lista = lista.filter(p => 
        p.nome.toLowerCase().includes(termo) || 
        (p.codBarra && p.codBarra.includes(termo))
      );
    }

    this.listaProdutosFiltrada = lista;
  }

  // --- LÓGICA DO MODAL DE EDIÇÃO ---

  abrirModalEdicao(produto: SelectAllProdDTO): void {
    this.produtoEmEdicao = { ...produto }; 
    this.modalAberto = true;
  }

  fecharModal(): void {
    if (this.salvando) return;
    this.modalAberto = false;
    this.produtoEmEdicao = null;
  }

  salvarAlteracoes(): void {
    if (!this.produtoEmEdicao || this.salvando) return;
    this.salvando = true;

    const usuarioAtual = localStorage.getItem('usuarioLogado') || 'Sistema';

    this.authProduto.atualizarProduto(
      this.produtoEmEdicao.prodId,
      this.produtoEmEdicao.nome,
      this.produtoEmEdicao.marca,
      this.produtoEmEdicao.codBarra,
      this.produtoEmEdicao.quantidade,
      this.produtoEmEdicao.precoCusto,
      this.produtoEmEdicao.precoVenda,
      usuarioAtual
    ).subscribe({
      next: (resposta: any) => {
        this.salvando = false;
        this.authNotificacaoService.sucesso(resposta?.mensagem || 'Produto atualizado com sucesso!');
        this.fecharModal();
        this.carregarProdutos();
        this.cdr.detectChanges();
      },
      error: (erro: HttpErrorResponse) => {
        this.salvando = false;
        const mensagem = this.authNotificacaoService.extrairMensagemErro(erro, 'Erro ao atualizar produto.');
        this.authNotificacaoService.erro(mensagem);
        this.cdr.detectChanges();
      }
    });
  }

  // --- LÓGICA DO MODAL DE CONFIRMAÇÃO DE INATIVAÇÃO ---

  inativar(produto: SelectAllProdDTO, event: Event): void {
    event.stopPropagation();
    this.produtoParaInativar = produto;
    this.modalConfirmacaoInativarAberto = true;
  }

  fecharModalInativacao(): void {
    if (this.inativandoProduto) return;
    this.modalConfirmacaoInativarAberto = false;
    this.produtoParaInativar = null;
  }

  confirmarInativacaoProduto(): void {
    if (!this.produtoParaInativar || this.inativandoProduto) return;
    this.inativandoProduto = true;

    const usuarioAtual = localStorage.getItem('usuarioLogado') || 'Sistema';
    
    this.authProduto.inativarProduto(this.produtoParaInativar.prodId, usuarioAtual).subscribe({
      next: (resposta: any) => {
        this.inativandoProduto = false;
        this.modalConfirmacaoInativarAberto = false;
        this.produtoParaInativar = null;
        this.authNotificacaoService.sucesso(resposta?.mensagem || 'Produto inativado com sucesso!');
        this.carregarProdutos();
        this.cdr.detectChanges();
      },
      error: (erro: HttpErrorResponse) => {
        this.inativandoProduto = false;
        const mensagem = this.authNotificacaoService.extrairMensagemErro(erro, 'Erro ao inativar produto.');
        this.authNotificacaoService.erro(mensagem);
        this.cdr.detectChanges();
      }
    });
  }
}