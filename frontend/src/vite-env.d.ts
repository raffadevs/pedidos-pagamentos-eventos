/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_PEDIDO_API_URL: string;
  readonly VITE_ESTOQUE_API_URL: string;
  readonly VITE_PAGAMENTO_API_URL: string;
  readonly VITE_NOTIFICACAO_API_URL: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
