import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms'; // <-- ADICIONE ESTE IMPORT
import { RelatorioProdutoService } from '../../../services/relatorio-produto';
import { RelatorioEstoqueProduto } from '../../../models/relatorioEstoqueProduto';

@Component({
  selector: 'app-relatorio-produtos',
  standalone: true,
  imports: [CommonModule, FormsModule], // <-- ADICIONE FormsModule AQUI
  templateUrl: './relatorio-produto.html',
  styleUrl: './relatorio-produto.css'
})
export class RelatorioProdutosComponent implements OnInit {
  produtos: RelatorioEstoqueProduto[] = [];
  termoBusca = ''; // <-- NOVO CAMPO
  carregando = true;
  erro = '';

  constructor(private relatorioService: RelatorioProdutoService) {}

  ngOnInit(): void {
    this.carregarRelatorio();
  }

  carregarRelatorio(): void {
    this.carregando = true;
    this.erro = '';

    this.relatorioService.buscarRelatorioProdutosAtivos().subscribe({
      next: (dados) => {
        this.produtos = dados;
        this.carregando = false;
      },
      error: (err) => {
        console.error('Erro ao buscar relatório de produtos:', err);
        this.erro = 'Não foi possível carregar o relatório de produtos.';
        this.carregando = false;
      }
    });
  }

  // <-- NOVO GETTER PARA FILTRAR
  get produtosFiltrados(): RelatorioEstoqueProduto[] {
    const termo = this.termoBusca.trim().toLowerCase();

    if (!termo) {
      return this.produtos;
    }

    return this.produtos.filter(item =>
      item.nome?.toLowerCase().includes(termo) ||
      item.cod_barra?.toLowerCase() === termo ||
      String(item.prod_id) === termo
    );
  }
}