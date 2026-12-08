import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Equipamento } from '../../models/equipamento'; 
import { EquipamentoService } from '../../services/auth-cadastro-equipamento'; 
import { AuthNotificacaoService } from '../../services/auth-notificacao';

@Component({
  selector: 'app-equipamento',
  standalone: true, 
  imports: [CommonModule, ReactiveFormsModule], 
  templateUrl: './equipamento.html',
  styleUrls: ['./equipamento.css']
})
export class EquipamentoComponent implements OnInit {
  equipamentos: Equipamento[] = [];
  equipamentoForm: FormGroup;
  editandoId: number | null = null;
  salvando: boolean = false;

  // Variáveis do Modal de Confirmação de Exclusão/Inativação
  mostrarModalExclusao: boolean = false;
  equipamentoParaExcluir: Equipamento | null = null;
  excluindoEquipamento: boolean = false;

  constructor(
    private fb: FormBuilder,
    private equipamentoService: EquipamentoService,
    private authNotificacaoService: AuthNotificacaoService,
    private cdr: ChangeDetectorRef
  ) {
    this.equipamentoForm = this.fb.group({
      modelo: ['', Validators.required],
      numeroSerie: ['', Validators.required],
    });
  }

  ngOnInit(): void {
    this.carregarEquipamentos();
  }

  carregarEquipamentos(): void {
    this.equipamentoService.listar().subscribe({
      next: (dados) => {
        this.equipamentos = dados;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Erro ao carregar equipamentos', err);
        this.cdr.detectChanges();
      }
    });
  }

  salvar(): void {
    if (this.equipamentoForm.invalid || this.salvando) return;
    this.salvando = true;

    const dadosForm = this.equipamentoForm.value;

    if (this.editandoId) {
      this.equipamentoService.atualizar(this.editandoId, dadosForm).subscribe({
        next: (resposta: any) => {
          this.salvando = false;
          this.authNotificacaoService.sucesso(resposta?.mensagem || 'Equipamento atualizado com sucesso!');
          this.carregarEquipamentos();
          this.cancelarEdicao();
          this.cdr.detectChanges();
        },
        error: (erro: HttpErrorResponse) => {
          this.salvando = false;
          const msg = this.authNotificacaoService.extrairMensagemErro(erro, 'Erro ao atualizar o equipamento.');
          this.authNotificacaoService.erro(msg);
          this.cdr.detectChanges();
        }
      });
    } else {
      this.equipamentoService.cadastrar(dadosForm).subscribe({
        next: (resposta: any) => {
          this.salvando = false;
          this.authNotificacaoService.sucesso(resposta?.mensagem || 'Equipamento cadastrado com sucesso!');
          this.carregarEquipamentos();
          this.equipamentoForm.reset();
          this.cdr.detectChanges();
        },
        error: (erro: HttpErrorResponse) => {
          this.salvando = false;
          const msg = this.authNotificacaoService.extrairMensagemErro(erro, 'Erro ao cadastrar o equipamento.');
          this.authNotificacaoService.erro(msg);
          this.cdr.detectChanges();
        }
      });
    }
  }

  editar(equipamento: Equipamento): void {
    if (!equipamento.id) return;
    this.editandoId = equipamento.id;
    this.equipamentoForm.patchValue({
      modelo: equipamento.modelo,
      numeroSerie: equipamento.numeroSerie
    });
  }

  cancelarEdicao(): void {
    this.editandoId = null;
    this.equipamentoForm.reset();
  }

  // --- MODAL DE CONFIRMAÇÃO DE EXCLUSÃO / INATIVAÇÃO ---

  abrirModalExclusao(equipamento: Equipamento): void {
    if (!equipamento.id) return;
    this.equipamentoParaExcluir = equipamento;
    this.mostrarModalExclusao = true;
  }

  fecharModalExclusao(): void {
    if (this.excluindoEquipamento) return;
    this.mostrarModalExclusao = false;
    this.equipamentoParaExcluir = null;
  }

  confirmarExclusaoEquipamento(): void {
    if (!this.equipamentoParaExcluir?.id || this.excluindoEquipamento) return;

    this.excluindoEquipamento = true;
    const idExcluido = this.equipamentoParaExcluir.id;
    const modeloExcluido = this.equipamentoParaExcluir.modelo;

    this.equipamentoService.deletar(idExcluido).subscribe({
      next: (resposta: any) => {
        this.excluindoEquipamento = false;
        this.mostrarModalExclusao = false;
        this.equipamentoParaExcluir = null;

        if (this.editandoId === idExcluido) {
          this.cancelarEdicao();
        }

        this.authNotificacaoService.sucesso(
          resposta?.mensagem || `Equipamento "${modeloExcluido}" removido com sucesso!`
        );
        this.carregarEquipamentos();
        this.cdr.detectChanges();
      },
      error: (erro: HttpErrorResponse) => {
        this.excluindoEquipamento = false;
        const msg = this.authNotificacaoService.extrairMensagemErro(erro, 'Erro ao remover o equipamento.');
        this.authNotificacaoService.erro(msg);
        this.cdr.detectChanges();
      }
    });
  }
}