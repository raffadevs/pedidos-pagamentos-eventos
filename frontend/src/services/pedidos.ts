import { pedidoApi } from './api';
import type { Pedido } from '../types/api';

export interface CriarPedidoItem {
  produtoId: number;
  quantidade: number;
  preco: string;
}

export async function listarPedidos(): Promise<Pedido[]> {
  const { data } = await pedidoApi.get<Pedido[]>('/api/pedidos');
  return data;
}

export async function buscarPedido(id: number): Promise<Pedido> {
  const { data } = await pedidoApi.get<Pedido>(`/api/pedidos/${id}`);
  return data;
}

export async function criarPedido(clienteId: number, itens: CriarPedidoItem[]): Promise<Pedido> {
  const { data } = await pedidoApi.post<Pedido>('/api/pedidos', { clienteId, itens });
  return data;
}
