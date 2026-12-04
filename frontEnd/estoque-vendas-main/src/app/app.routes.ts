import { RouterModule, Routes } from '@angular/router';
import { Login } from './components/login/login';
import { Dashboard } from './components/dashboard/dashboard';
import { NgModule } from '@angular/core';
import { CadastroUsuario } from './components/cadastro-usuario/cadastro-usuario';
import { CadastroProduto } from './components/cadastro-produto/cadastro-produto';
import { Movimentacao } from './components/movimentacao/movimentacao';
import { FormaPagamento } from './components/forma-pagamento/forma-pagamento';
import { authGuard } from './guards/auth-guard';
import { CadastroCliente } from './components/cadastro-cliente/cadastro-cliente';
import { Servicos } from './components/servicos/servicos';
import { Pedido } from './components/pedido/pedido';
import { OsComponent } from './components/os/os';
import { RelatoriosComponent } from './components/relatorios/relatorios';
// IMPORTAÇÃO ADICIONADA:
import { RelatorioUsuariosComponent } from './components/relatorios/relatorios-usuarios/relatorio-usuario';
import { RelatorioProdutosComponent } from './components/relatorios/relatorio-produtos/relatorio-produto';

// 1. ADICIONAMOS O IMPORT DO EQUIPAMENTO AQUI
import { EquipamentoComponent } from './components/Equipamento/equipamento';

// aqui criamos as rotas das paginas
export const routes: Routes = [
    {path: '', component: Login},
    {path: 'dashboard', component: Dashboard, canActivate: [authGuard]},
    {path: 'cadastro-cliente', component: CadastroCliente, canActivate: [authGuard]},
    {path: 'cadastro-usuario', component: CadastroUsuario, canActivate: [authGuard]},
    {path: 'cadastro-produto', component: CadastroProduto, canActivate: [authGuard]},
    
    // 2. ADICIONAMOS A ROTA DO EQUIPAMENTO AQUI
    {path: 'equipamento', component: EquipamentoComponent, canActivate: [authGuard]},
    
    {path: 'movimentacao', component: Movimentacao, canActivate: [authGuard]},
    {path: 'servicos', component: Servicos, canActivate: [authGuard]},
    {path: 'forma-pagamento', component: FormaPagamento, canActivate: [authGuard]},
    {path: 'pedido', component: Pedido, canActivate: [authGuard]},
    
    // ROTA DA ORDEM DE SERVIÇO
    {path: 'os', component: OsComponent, canActivate: [authGuard]},
    
    // ROTAS DE RELATÓRIOS (Antes da rota curinga)
    { path: 'relatorios', component: RelatoriosComponent, canActivate: [authGuard] },
    { path: 'relatorios/usuarios-inativos', component: RelatorioUsuariosComponent, canActivate: [authGuard] },
    { path: 'relatorios/produtos', component: RelatorioProdutosComponent, canActivate: [authGuard] },
    
    // rota para caso o usuario digite algo que nao existe, ele cai no login de novo (SEMPRE POR ÚLTIMO)
    {path: '**', redirectTo: ''}
];

@NgModule({
    imports: [RouterModule.forRoot(routes)], // isso e para que o roteador saiba nossas rotas
    exports: [RouterModule]  // exporta para o resto do projeto
})
export class AppRoutingModule {}