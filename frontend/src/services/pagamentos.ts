import { pagamentoApi } from './api';
import type { Cobranca } from '../types/api';

export async function buscarCobrancaPorPedido(pedidoId: number): Promise<Cobranca | null> {
  try {
    const { data } = await pagamentoApi.get<Cobranca>(`/api/pagamentos/pedido/${pedidoId}`);
    return data;
  } catch (e: any) {
    if (e?.response?.status === 404) return null;
    throw e;
  }
}

export async function confirmarPagamento(pedidoId: number): Promise<Cobranca> {
  const { data } = await pagamentoApi.post<Cobranca>(`/api/pagamentos/${pedidoId}/confirmar`);
  return data;
}
