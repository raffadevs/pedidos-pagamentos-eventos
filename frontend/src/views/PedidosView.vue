<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { criarPedido, listarPedidos } from '../services/pedidos';
import { listarProdutos } from '../services/produtos';
import type { Pedido, Produto } from '../types/api';

const produtos = ref<Produto[]>([]);
const pedidos = ref<Pedido[]>([]);
const carregando = ref(true);
const erro = ref('');
const criando = ref(false);

const carrinho = reactive<Record<number, number>>({}); // produtoId -> quantidade

const itensCarrinho = computed(() =>
    Object.entries(carrinho)
        .filter(([, qtd]) => qtd > 0)
        .map(([produtoId, quantidade]) => {
          const produto = produtos.value.find((p) => p.id === Number(produtoId))!;
          return { produto, quantidade };
        })
);

const totalCarrinho = computed(() =>
    itensCarrinho.value.reduce((soma, item) => soma + Number(item.produto.preco) * item.quantidade, 0)
);

async function carregar() {
  carregando.value = true;
  try {
    const [listaProdutos, listaPedidos] = await Promise.all([listarProdutos(), listarPedidos()]);
    produtos.value = listaProdutos;
    pedidos.value = listaPedidos.sort((a, b) => b.id - a.id);
  } catch {
    erro.value = 'Não foi possível carregar produtos e pedidos.';
  } finally {
    carregando.value = false;
  }
}

async function finalizarPedido() {
  if (itensCarrinho.value.length === 0) return;
  criando.value = true;
  erro.value = '';
  try {
    await criarPedido(1, itensCarrinho.value.map((item) => ({
      produtoId: item.produto.id,
      quantidade: item.quantidade,
      preco: item.produto.preco,
    })));
    Object.keys(carrinho).forEach((k) => delete carrinho[Number(k)]);
    await carregar();
  } catch {
    erro.value = 'Não foi possível criar o pedido.';
  } finally {
    criando.value = false;
  }
}

function classeStatus(status: string): string {
  switch (status) {
    case 'CONFIRMADO': return 'bg-green-100 text-green-700';
    case 'CANCELADO': return 'bg-red-100 text-red-700';
    case 'AGUARDANDO_PAGAMENTO': return 'bg-amber-100 text-amber-700';
    default: return 'bg-slate-100 text-slate-600';
  }
}

onMounted(carregar);
</script>

<template>
  <div class="max-w-4xl mx-auto px-5 py-8 grid grid-cols-1 md:grid-cols-2 gap-8">
    <section>
      <h1 class="text-lg font-bold text-slate-900">Novo pedido</h1>
      <p class="text-sm text-slate-500 mt-1">Escolha produtos e finalize para disparar a saga.</p>

      <div v-if="!carregando" class="mt-4 flex flex-col gap-2">
        <div v-for="produto in produtos" :key="produto.id"
             class="bg-white border border-slate-200 rounded-lg p-3 flex items-center justify-between">
          <div>
            <p class="font-medium text-slate-900">{{ produto.nome }}</p>
            <p class="text-xs text-slate-500">R$ {{ produto.preco }} · {{ produto.quantidadeDisponivel }} em estoque</p>
          </div>
          <input type="number" min="0" :max="produto.quantidadeDisponivel"
                 v-model.number="carrinho[produto.id]"
                 class="w-20 border border-slate-300 rounded-md px-2 py-1 text-sm" />
        </div>
      </div>

      <div v-if="itensCarrinho.length > 0" class="mt-4 bg-white border border-slate-200 rounded-lg p-4">
        <p class="text-sm font-semibold text-slate-700">Total: R$ {{ totalCarrinho.toFixed(2) }}</p>
        <button type="button" :disabled="criando"
                class="mt-2 bg-indigo-600 hover:bg-indigo-700 disabled:opacity-60 text-white font-semibold rounded-md px-4 py-2 text-sm"
                @click="finalizarPedido">
          {{ criando ? 'Enviando...' : 'Finalizar pedido' }}
        </button>
      </div>

      <p v-if="erro" class="text-sm text-red-600 mt-3">{{ erro }}</p>
    </section>

    <section>
      <div class="flex items-center justify-between">
        <h2 class="text-lg font-bold text-slate-900">Pedidos</h2>
        <button type="button" class="text-sm text-indigo-600" @click="carregar">atualizar</button>
      </div>

      <div v-if="carregando" class="text-sm text-slate-500 mt-4">Carregando...</div>
      <ul v-else class="mt-4 flex flex-col gap-2">
        <li v-for="pedido in pedidos" :key="pedido.id">
          <RouterLink :to="`/pedidos/${pedido.id}`"
                      class="block bg-white border border-slate-200 rounded-lg p-3 hover:border-indigo-400">
            <div class="flex items-center justify-between">
              <span class="font-medium text-slate-900">Pedido #{{ pedido.id }}</span>
              <span class="text-xs font-semibold px-2 py-0.5 rounded-full" :class="classeStatus(pedido.status)">
                {{ pedido.status.toLowerCase().replace('_', ' ') }}
              </span>
            </div>
            <p class="text-xs text-slate-500 mt-1">R$ {{ pedido.valorTotal }}</p>
          </RouterLink>
        </li>
        <li v-if="pedidos.length === 0" class="text-sm text-slate-500">Nenhum pedido ainda.</li>
      </ul>
    </section>
  </div>
</template>
