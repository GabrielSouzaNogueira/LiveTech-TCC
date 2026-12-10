import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthGerenciadorUsuario } from '../../services/auth-gerenciador-usuario';
import { CommonModule } from '@angular/common';
import { UserSelectDTO } from '../../models/user-select.dto';
import { NgxMaskDirective } from 'ngx-mask';
import { AuthNotificacaoService } from '../../services/auth-notificacao';

@Component({
  selector: 'app-gerenciador-usuario',
  standalone: true,
  imports: [FormsModule, CommonModule, NgxMaskDirective],
  templateUrl: './gerenciador-usuario.html',
  styleUrl: './gerenciador-usuario.css',
})
export class GerenciadorUsuario implements OnInit {
  listaUsuariosGeral: UserSelectDTO[] = [];
  listaUsuariosFiltrada: UserSelectDTO[] = [];

  termoBusca: string = '';
  filtroStatus: string = 'TODOS';
  carregandoLista: boolean = false;

  // Controle do Modal de Edição
  usuarioEmEdicao: UserSelectDTO | null = null;
  senhaDigitada: string = '';
  modalAberto: boolean = false;
  salvando: boolean = false;

  // Controle do Modal de Confirmação de Inativação
  usuarioParaInativar: UserSelectDTO | null = null;
  modalConfirmacaoInativarAberto: boolean = false;
  inativandoUsuario: boolean = false;

  constructor(
    private AuthGerenciadorUsuarioService: AuthGerenciadorUsuario,
    private cdr: ChangeDetectorRef,
    private AuthNotificacaoService: AuthNotificacaoService
  ) {}

  ngOnInit(): void {
    this.carregarListaUsuarios();
  }

  carregarListaUsuarios(): void {
    this.carregandoLista = true;
    this.AuthGerenciadorUsuarioService.listarUsuarios().subscribe({
      next: (dados) => {
        this.listaUsuariosGeral = dados;
        this.aplicarFiltros();
        this.carregandoLista = false;
        this.cdr.detectChanges();
      },
      error: (erro) => {
        console.error('Erro ao buscar usuários', erro);
        this.carregandoLista = false;
        this.cdr.detectChanges();
      }
    });
  }

  aplicarFiltros(): void {
    let lista = this.listaUsuariosGeral;

    if (this.filtroStatus !== 'TODOS') {
      lista = lista.filter(u => u.status === this.filtroStatus);
    }

    if (this.termoBusca) {
      const termo = this.termoBusca.toLowerCase();
      lista = lista.filter(u => 
        u.nome.toLowerCase().includes(termo) || 
        (u.email && u.email.toLowerCase().includes(termo))
      );
    }

    this.listaUsuariosFiltrada = lista;
  }

  abrirModalEdicao(usuario: UserSelectDTO): void {
    this.usuarioEmEdicao = { ...usuario };

    // Se vier apenas "(" ou caracteres sem números do banco, limpa o campo
    const digitosTelefone = (this.usuarioEmEdicao.telefone || '').replace(/\D/g, '');
    if (!digitosTelefone) {
      this.usuarioEmEdicao.telefone = '';
    }

    if (this.usuarioEmEdicao.cargo) {
      this.usuarioEmEdicao.cargo = this.usuarioEmEdicao.cargo.toUpperCase();
    }
    this.senhaDigitada = '';
    this.modalAberto = true;
  }

  limparTelefoneSeIncompleto(event: Event): void {
    if (!this.usuarioEmEdicao) return;
    const input = event.target as HTMLInputElement;
    const digitos = (input.value || '').replace(/\D/g, '');

    if (!digitos) {
      this.usuarioEmEdicao.telefone = '';
      input.value = '';
    }
  }

  fecharModal(): void {
    if (this.salvando) return;
    this.modalAberto = false;
    this.usuarioEmEdicao = null;
    this.senhaDigitada = '';
  }

  inativarUsuario(usuario: UserSelectDTO, event: Event): void {
    event.stopPropagation();
    this.usuarioParaInativar = usuario;
    this.modalConfirmacaoInativarAberto = true;
  }

  fecharModalInativacao(): void {
    if (this.inativandoUsuario) return;
    this.modalConfirmacaoInativarAberto = false;
    this.usuarioParaInativar = null;
  }

  confirmarInativacaoUsuario(): void {
    if (!this.usuarioParaInativar || this.inativandoUsuario) return;
    this.inativandoUsuario = true;

    const usuarioAtual = localStorage.getItem('usuarioLogado') || 'Sistema';
    this.AuthGerenciadorUsuarioService.inativarUsuario(this.usuarioParaInativar.userId, usuarioAtual).subscribe({
      next: (resposta) => {
        this.inativandoUsuario = false;
        this.modalConfirmacaoInativarAberto = false;
        this.usuarioParaInativar = null;
        this.AuthNotificacaoService.sucesso(resposta?.mensagem || 'Usuário inativado com sucesso!');
        this.carregarListaUsuarios();
        this.cdr.detectChanges();
      },
      error: (erro: HttpErrorResponse) => {
        this.inativandoUsuario = false;
        const mensagem = this.AuthNotificacaoService.extrairMensagemErro(erro, 'Erro ao inativar usuário.');
        this.AuthNotificacaoService.erro(mensagem);
        this.cdr.detectChanges();
      }
    });
  }

  executarGerenciadorUsuario(): void {
    if (!this.usuarioEmEdicao || this.salvando) return;
    this.salvando = true;

    const usuarioAtual = localStorage.getItem('usuarioLogado') || 'Sistema';

    this.AuthGerenciadorUsuarioService.atualizarUsuario(
      this.usuarioEmEdicao.userId, 
      this.usuarioEmEdicao.nome, 
      this.senhaDigitada, 
      this.usuarioEmEdicao.email, 
      this.usuarioEmEdicao.telefone,
      this.usuarioEmEdicao.cargo, 
      usuarioAtual
    ).subscribe({
      next: (resposta) => {
        this.salvando = false;
        this.AuthNotificacaoService.sucesso(resposta?.mensagem || 'Usuário atualizado com sucesso!');
        this.fecharModal();
        this.carregarListaUsuarios();
        this.cdr.detectChanges();
      },
      error: (erro: HttpErrorResponse) => {
        this.salvando = false;
        const msg = this.AuthNotificacaoService.extrairMensagemErro(erro, 'Erro ao atualizar usuário.');
        this.AuthNotificacaoService.erro(msg);
        this.cdr.detectChanges();
      }
    });
  }
}