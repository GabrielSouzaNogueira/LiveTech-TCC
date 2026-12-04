import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { RelatorioEstoqueProduto } from '../models/relatorioEstoqueProduto';

@Injectable({
  providedIn: 'root'
})
export class RelatorioProdutoService {
  private readonly apiUrl = 'http://localhost:8080/relatorio/produto';

  constructor(private http: HttpClient) {}

  buscarRelatorioProdutosAtivos(): Observable<RelatorioEstoqueProduto[]> {
    return this.http.get<RelatorioEstoqueProduto[]>(this.apiUrl);
  }
}