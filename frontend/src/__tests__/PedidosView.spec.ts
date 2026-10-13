import { describe, expect, it, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import { createMemoryHistory, createRouter } from 'vue-router';
import PedidosView from '../views/PedidosView.vue';
import * as pedidosService from '../services/pedidos';
import * as produtosService from '../services/produtos';
import type { Pedido, Produto } from '../types/api';

vi.mock('../services/pedidos');
vi.mock('../services/produtos');

function produtoDeExemplo(): Produto {
  return { id: 1, nome: 'Teclado mecânico', preco: '350.00', quantidadeDisponivel: 20 };
}

function pedidoDeExemplo(): Pedido {
  return {
    id: 1, clienteId: 1, status: 'CRIADO', valorTotal: '350.00',
    criadoEm: new Date().toISOString(), atualizadoEm: new Date().toISOString(),
    itens: [{ produtoId: 1, quantidade: 1, preco: '350.00' }],
  };
}

async function montarComRouter() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [{ path: '/', name: 'pedidos', component: PedidosView }],
  });
  router.push('/');
  await router.isReady();
  return mount(PedidosView, { global: { plugins: [router] } });
}

function flushPromises() {
  return new Promise((resolve) => setTimeout(resolve, 0));
}

describe('PedidosView', () => {
  it('lista produtos e pedidos existentes', async () => {
    vi.mocked(produtosService.listarProdutos).mockResolvedValue([produtoDeExemplo()]);
    vi.mocked(pedidosService.listarPedidos).mockResolvedValue([pedidoDeExemplo()]);

    const wrapper = await montarComRouter();
    await flushPromises();

    expect(wrapper.text()).toContain('Teclado mecânico');
    expect(wrapper.text()).toContain('Pedido #1');
  });

  it('cria um pedido com os itens selecionados', async () => {
    vi.mocked(produtosService.listarProdutos).mockResolvedValue([produtoDeExemplo()]);
    vi.mocked(pedidosService.listarPedidos).mockResolvedValue([]);
    vi.mocked(pedidosService.criarPedido).mockResolvedValue(pedidoDeExemplo());

    const wrapper = await montarComRouter();
    await flushPromises();

    await wrapper.find('input[type="number"]').setValue(2);
    await flushPromises();
    await wrapper.find('button').trigger('click');
    await flushPromises();

    expect(pedidosService.criarPedido).toHaveBeenCalledWith(1, [
      { produtoId: 1, quantidade: 2, preco: '350.00' },
    ]);
  });
});
