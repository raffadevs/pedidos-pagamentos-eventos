import { createRouter, createWebHistory } from 'vue-router';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'pedidos', component: () => import('../views/PedidosView.vue') },
    {
      path: '/pedidos/:id',
      name: 'pedido-detalhe',
      component: () => import('../views/PedidoDetalheView.vue'),
      props: (route) => ({ id: Number(route.params.id) }),
    },
  ],
});

export default router;
