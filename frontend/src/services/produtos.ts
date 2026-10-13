import { estoqueApi } from './api';
import type { Produto } from '../types/api';

export async function listarProdutos(): Promise<Produto[]> {
  const { data } = await estoqueApi.get<Produto[]>('/api/produtos');
  return data;
}
