<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue';
import { buscarPedido } from '../services/pedidos';
import { buscarCobrancaPorPedido, confirmarPagamento } from '../services/pagamentos';
import { listarNotificacoesPorPedido } from '../services/notificacoes';
import type { Cobranca, Notificacao, Pedido } from '../types/api';

const props = defineProps<{ id: number }>();

const pedido = ref<Pedido | null>(null);
const cobranca = ref<Cobranca | null>(null);
const notificacoes = ref<Notificacao[]>([]);
const carregando = ref(true);
const confirmando = ref(false);
const erro = ref('');

let intervalo: ReturnType<typeof setInterval> | null = null;

async function carregar() {
  try {
    const [dadosPedido, dadosCobranca, dadosNotificacoes] = await Promise.all([
      buscarPedido(props.id),
      buscarCobrancaPorPedido(props.id),
      listarNotificacoesPorPedido(props.id),
    ]);
    pedido.value = dadosPedido;
    cobranca.value = dadosCobranca;
    notificacoes.value = dadosNotificacoes;
  } catch {
    erro.value = 'Não foi possível carregar este pedido.';
  } finally {
    carregando.value = false;
  }
}

async function simularPagamento() {
  confirmando.value = true;
  try {
    await confirmarPagamento(props.id);
    await carregar();
  } catch (e: any) {
    erro.value = e?.response?.data?.erro ?? 'Não foi possível confirmar o pagamento.';
  } finally {
    confirmando.value = false;
  }
}

function formatarData(iso: string): string {
  return new Date(iso).toLocaleString('pt-BR');
}

onMounted(() => {
  carregar();
  // A saga avança de forma assíncrona entre serviços (outbox + fila); o
  // painel re-consulta periodicamente em vez de manter uma conexão aberta.
  intervalo = setInterval(carregar, 3000);
});

onUnmounted(() => {
  if (intervalo) clearInterval(intervalo);
});
</script>

<template>
  <div class="max-w-2xl mx-auto px-5 py-8">
    <RouterLink to="/" class="text-sm text-slate-500">&larr; todos os pedidos</RouterLink>

    <div v-if="carregando" class="text-sm text-slate-500 mt-4">Carregando...</div>
    <p v-else-if="erro && !pedido" class="text-sm text-red-600 mt-4">{{ erro }}</p>

    <template v-else-if="pedido">
      <h1 class="text-xl font-bold text-slate-900 mt-2">Pedido #{{ pedido.id }}</h1>
      <p class="text-sm text-slate-500">status: {{ pedido.status.toLowerCase().replace('_', ' ') }}</p>

      <div class="mt-4 bg-white border border-slate-200 rounded-lg p-4">
        <p class="text-sm font-semibold text-slate-700 mb-2">Itens</p>
        <ul class="text-sm text-slate-600 flex flex-col gap-1">
          <li v-for="(item, i) in pedido.itens" :key="i">
            produto #{{ item.produtoId }} × {{ item.quantidade }} — R$ {{ item.preco }}
          </li>
        </ul>
        <p class="text-sm font-semibold text-slate-900 mt-2">Total: R$ {{ pedido.valorTotal }}</p>
      </div>

      <div v-if="cobranca" class="mt-4 bg-white border border-slate-200 rounded-lg p-4">
        <p class="text-sm font-semibold text-slate-700">Pagamento PIX</p>
        <p class="text-sm text-slate-600 mt-1">código: {{ cobranca.codigoPix }}</p>
        <p class="text-sm text-slate-600">status: {{ cobranca.status.toLowerCase() }}</p>
        <p class="text-xs text-slate-400">expira em {{ formatarData(cobranca.expiraEm) }}</p>

        <button v-if="cobranca.status === 'PENDENTE'" type="button" :disabled="confirmando"
                class="mt-3 bg-indigo-600 hover:bg-indigo-700 disabled:opacity-60 text-white font-semibold rounded-md px-4 py-2 text-sm"
                @click="simularPagamento">
          {{ confirmando ? 'Confirmando...' : 'Simular pagamento do PIX' }}
        </button>
      </div>
      <div v-else-if="pedido.status === 'CRIADO'" class="mt-4 text-sm text-slate-500">
        Aguardando confirmação de estoque para gerar o PIX...
      </div>

      <p v-if="erro" class="text-sm text-red-600 mt-3">{{ erro }}</p>

      <div class="mt-4">
        <p class="text-sm font-semibold text-slate-700 mb-2">Linha do tempo</p>
        <ul class="flex flex-col gap-2">
          <li v-for="notificacao in notificacoes" :key="notificacao.id"
              class="bg-white border border-slate-200 rounded-lg p-3 text-sm">
            <p class="text-slate-900">{{ notificacao.mensagem }}</p>
            <p class="text-xs text-slate-400 mt-1">{{ formatarData(notificacao.enviadoEm) }}</p>
          </li>
          <li v-if="notificacoes.length === 0" class="text-sm text-slate-400">Nenhuma notificação ainda.</li>
        </ul>
      </div>
    </template>
  </div>
</template>
