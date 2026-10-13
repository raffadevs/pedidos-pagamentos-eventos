export interface Produto {
  id: number;
  nome: string;
  preco: string;
  quantidadeDisponivel: number;
}

export type StatusPedido = 'CRIADO' | 'AGUARDANDO_PAGAMENTO' | 'CONFIRMADO' | 'CANCELADO';

export interface ItemPedido {
  produtoId: number;
  quantidade: number;
  preco: string;
}

export interface Pedido {
  id: number;
  clienteId: number;
  status: StatusPedido;
  valorTotal: string;
  criadoEm: string;
  atualizadoEm: string;
  itens: ItemPedido[];
}

export type StatusCobranca = 'PENDENTE' | 'PAGA' | 'EXPIRADA';

export interface Cobranca {
  pedidoId: number;
  valor: string;
  codigoPix: string;
  status: StatusCobranca;
  expiraEm: string;
}

export interface Notificacao {
  id: number;
  pedidoId: number;
  tipo: string;
  mensagem: string;
  enviadoEm: string;
}
