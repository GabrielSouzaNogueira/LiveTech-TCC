import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgxMaskDirective } from 'ngx-mask';
import { ClienteSelectDTO } from '../../models/cliente-select-dto';
import { AuthGerenciadorCliente } from '../../services/auth-gerenciador-cliente';
import { AuthNotificacaoService } from '../../services/auth-notificacao';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-gerenciador-cliente',
  imports: [FormsModule, CommonModule, NgxMaskDirective],
  templateUrl: './gerenciador-cliente.html',
  styleUrl: './gerenciador-cliente.css',
  standalone: true
})
export class GerenciadorCliente implements OnInit {
  listaClientesGeral: ClienteSelectDTO[] = [];
  listaClientesFiltrada: ClienteSelectDTO[] = [];

  termoBusca: string = '';
  carregandoLista: boolean = false;

  // Controle do Modal de Edição
  clienteEmEdicao: ClienteSelectDTO | null = null;
  modalAberto: boolean = false;
  salvando: boolean = false;

  // Controle do Modal de Confirmação de Inativação
  clienteParaInativar: ClienteSelectDTO | null = null;
  modalConfirmacaoInativarAberto: boolean = false;
  inativandoCliente: boolean = false;

  constructor(
    private AuthGerenciadorClienteService: AuthGerenciadorCliente,
    private cdr: ChangeDetectorRef,
    private AuthNotificacaoService: AuthNotificacaoService
  ) {}

  ngOnInit(): void {
    this.carregarListaClientes();
  }

  carregarListaClientes(): void {
    this.carregandoLista = true;
    this.AuthGerenciadorClienteService.listarClientes().subscribe({
      next: (dados) => {
        this.listaClientesGeral = dados;
        this.aplicarFiltros();
        this.carregandoLista = false;
        this.cdr.detectChanges();
      },
      error: (erro) => {
        console.error('Erro ao buscar clientes', erro);
        this.carregandoLista = false;
        this.cdr.detectChanges();
      }
    });
  }

  aplicarFiltros(): void {
    let lista = this.listaClientesGeral;

    if (this.termoBusca) {
      const termo = this.termoBusca.toLowerCase();
      lista = lista.filter(c => 
        c.nome.toLowerCase().includes(termo) || 
        (c.sobrenome && c.sobrenome.toLowerCase().includes(termo)) ||
        (c.email && c.email.toLowerCase().includes(termo))
      );
    }
    this.listaClientesFiltrada = lista;
  }

  abrirModalEdicao(cliente: ClienteSelectDTO): void {
    this.clienteEmEdicao = { ...cliente };
    this.modalAberto = true;
  }

  fecharModal(): void {
    if (this.salvando) return;
    this.modalAberto = false;
    this.clienteEmEdicao = null;
  }

  inativarCliente(cliente: ClienteSelectDTO, event: Event): void {
    event.stopPropagation();
    this.clienteParaInativar = cliente;
    this.modalConfirmacaoInativarAberto = true;
  }

  fecharModalInativacao(): void {
    if (this.inativandoCliente) return;
    this.modalConfirmacaoInativarAberto = false;
    this.clienteParaInativar = null;
  }

  confirmarInativacaoCliente(): void {
    if (!this.clienteParaInativar || this.inativandoCliente) return;
    this.inativandoCliente = true;

    const usuarioAtual = localStorage.getItem('usuarioLogado') || 'Sistema';
    this.AuthGerenciadorClienteService.inativarCliente(this.clienteParaInativar.id, usuarioAtual).subscribe({
      next: (resposta) => {
        this.inativandoCliente = false;
        this.modalConfirmacaoInativarAberto = false;
        this.clienteParaInativar = null;
        this.AuthNotificacaoService.sucesso(resposta?.mensagem || 'Cliente inativado com sucesso!');
        this.carregarListaClientes();
        this.cdr.detectChanges();
      },
      error: (erro: HttpErrorResponse) => {
        this.inativandoCliente = false;
        const mensagem = this.AuthNotificacaoService.extrairMensagemErro(erro, 'Erro ao inativar cliente.');
        this.AuthNotificacaoService.erro(mensagem);
        this.cdr.detectChanges();
      }
    });
  }

  executarGerenciadorCliente(): void {
    if (!this.clienteEmEdicao || this.salvando) return;
    this.salvando = true;

    const usuarioAtual = localStorage.getItem('usuarioLogado') || 'Sistema';

    this.AuthGerenciadorClienteService.atualizarCliente(
      this.clienteEmEdicao.id, 
      this.clienteEmEdicao.nome, 
      this.clienteEmEdicao.sobrenome, 
      this.clienteEmEdicao.email, 
      this.clienteEmEdicao.telefone, 
      usuarioAtual
    ).subscribe({
      next: (resposta) => {
        this.salvando = false;
        this.AuthNotificacaoService.sucesso(resposta?.mensagem || 'Cliente atualizado com sucesso!');
        this.fecharModal();
        this.carregarListaClientes();
        this.cdr.detectChanges();
      },
      error: (erro: HttpErrorResponse) => {
        this.salvando = false;
        const msg = this.AuthNotificacaoService.extrairMensagemErro(erro, 'Erro ao atualizar cliente.');
        this.AuthNotificacaoService.erro(msg);
        this.cdr.detectChanges();
      }
    });
  }
}