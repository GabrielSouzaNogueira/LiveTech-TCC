import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { 
  OsRequestDTO, OsListDTO, 
  ClienteResumoDTO, ProdutoResumoDTO, ServicoResumoDTO, EquipamentoResumoDTO 
} from '../models/os-dto'; 

@Injectable({
  providedIn: 'root',
})
export class AuthOS {
  private apiUrl = 'http://localhost:8080/os';
  
  private urlClientes = 'http://localhost:8080/cliente/listAll'; 
  private urlProdutos = 'http://localhost:8080/produto/listProd';
  private urlServicos = 'http://localhost:8080/servicos/listAll';
  private urlEquipamentos = 'http://localhost:8080/equipamento';

  constructor(private http: HttpClient) {}

  criarOS(dto: OsRequestDTO, usuarioLogado: string): Observable<OsListDTO> {
    const headers = new HttpHeaders({ 'X-Usuario-Logado': usuarioLogado });
    return this.http.post<OsListDTO>(`${this.apiUrl}/criar`, dto, { headers });
  }

  atualizarOS(id: number, dto: OsRequestDTO, usuarioLogado: string): Observable<any> {
    const headers = new HttpHeaders({ 'X-Usuario-Logado': usuarioLogado });
    return this.http.put<any>(`${this.apiUrl}/atualizar/${id}`, dto, { headers });
  }

  finalizarOS(id: number, usuarioLogado: string): Observable<any> {
    const headers = new HttpHeaders({ 'X-Usuario-Logado': usuarioLogado });
    return this.http.patch<any>(`${this.apiUrl}/finalizar/${id}`, {}, { headers });
  }

  listarTodas(): Observable<OsListDTO[]> {
    // Removemos o '/listar' do final, chamando apenas a rota raiz
    return this.http.get<OsListDTO[]>(this.apiUrl);
  }

  deletarOS(id: number, usuarioLogado?: string): Observable<any> {
    const usuario = usuarioLogado || localStorage.getItem('usuarioLogado') || 'Sistema';
    const headers = new HttpHeaders({ 'X-Usuario-Logado': usuario });
    return this.http.delete(`${this.apiUrl}/deletar/${id}`, { headers });
  }

  listarClientes(): Observable<ClienteResumoDTO[]> {
    return this.http.get<ClienteResumoDTO[]>(this.urlClientes);
  }

  listarProdutos(): Observable<ProdutoResumoDTO[]> {
    return this.http.get<ProdutoResumoDTO[]>(this.urlProdutos);
  }

  listarServicos(): Observable<ServicoResumoDTO[]> {
    return this.http.get<ServicoResumoDTO[]>(this.urlServicos);
  }

  // NOVO: Busca de equipamentos para o Modal
  pesquisarEquipamentosModal(termo: string): Observable<EquipamentoResumoDTO[]> {
    const headers = new HttpHeaders({ 'X-Usuario-Logado': localStorage.getItem('usuarioLogado') || 'Admin' });
    return this.http.get<EquipamentoResumoDTO[]>(`${this.urlEquipamentos}/buscar-modal?termo=${termo}`, { headers });
  }

  buscarDetalhesPorId(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/detalhes/${id}`);
  }
}