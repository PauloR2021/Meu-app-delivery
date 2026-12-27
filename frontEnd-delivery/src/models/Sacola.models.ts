export type TipoEntrega = 'ENTREGA' | 'RETIRADA';

export interface ItemAdicionarSacolaRequest {
  nome: string;
  quantidade: number;
}

export interface ItemSacolaResponse {
  id: number;
  nome: string;
  preco: number;
  quantidade: number;
  subtotal: number;
  imagemUrl: string | null;
}

export interface SacolaResponse {
  itens: ItemSacolaResponse[];
  quantidadeTotal: number;
  subtotal: number;
  taxaEntrega: number;
  valorTotal: number;
  tipoEntrega: TipoEntrega;
}

export interface AlterarTipoEntregaRequest {
  tipoEntrega: TipoEntrega;
}

export interface FinalizarPedidoRequest {
  enderecoEntrega: string | null;
}

export interface PedidoResponse {
  id: number;
  status: string;
  subtotal: number;
  taxaEntrega: number;
  valorTotal: number;
  tipoEntrega: TipoEntrega;
}
