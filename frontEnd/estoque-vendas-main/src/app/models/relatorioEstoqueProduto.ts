export interface RelatorioEstoqueProduto {
  prod_id: number;
  nome: string;
  cod_barra: string;
  marca: string;
  preco_custo: number;
  preco_venda: number;
  quantidade: number;
  data_cadastro: string;
  status: string;
}