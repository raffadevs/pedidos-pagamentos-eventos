import axios from 'axios';

// Sem API Gateway nesta versão (evolução listada no roadmap): o frontend
// conversa diretamente com cada serviço, em sua própria porta/origem.
export const pedidoApi = axios.create({ baseURL: import.meta.env.VITE_PEDIDO_API_URL ?? '' });
export const estoqueApi = axios.create({ baseURL: import.meta.env.VITE_ESTOQUE_API_URL ?? '' });
export const pagamentoApi = axios.create({ baseURL: import.meta.env.VITE_PAGAMENTO_API_URL ?? '' });
export const notificacaoApi = axios.create({ baseURL: import.meta.env.VITE_NOTIFICACAO_API_URL ?? '' });
