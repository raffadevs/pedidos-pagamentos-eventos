import { notificacaoApi } from './api';
import type { Notificacao } from '../types/api';

export async function listarNotificacoesPorPedido(pedidoId: number): Promise<Notificacao[]> {
  const { data } = await notificacaoApi.get<Notificacao[]>(`/api/notificacoes/pedido/${pedidoId}`);
  return data;
}
