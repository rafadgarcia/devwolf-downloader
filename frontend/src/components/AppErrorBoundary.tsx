import { Component, type ErrorInfo, type ReactNode } from 'react';

/** Chaves de cache local que podem ser limpas sem afetar arquivos da Galeria nem sessões. */
export const RECOVERABLE_STORAGE_KEYS = [
  'devwolf_local_jobs_v3',
  'devwolf_local_jobs_v2',
  'devwolf_recent_auto_downloads_v2',
  'devwolf_active_fingerprints_v2',
];

interface Props {
  children: ReactNode;
}

interface State {
  error: Error | null;
}

/**
 * Evita a tela em branco: se algum componente falhar ao renderizar (ex.: histórico local
 * corrompido), mostra uma tela de recuperação em vez de derrubar o app inteiro.
 */
export class AppErrorBoundary extends Component<Props, State> {
  state: State = { error: null };

  static getDerivedStateFromError(error: Error): State {
    return { error };
  }

  componentDidCatch(error: Error, info: ErrorInfo): void {
    // Diagnóstico apenas local (sem envio externo).
    console.error('Devwolf: falha de renderização', error, info.componentStack);
  }

  private retry = () => {
    this.setState({ error: null });
  };

  private clearLocalCacheAndReload = () => {
    for (const key of RECOVERABLE_STORAGE_KEYS) {
      try {
        window.localStorage.removeItem(key);
      } catch {
        // Ignorar falhas de armazenamento
      }
    }
    window.location.reload();
  };

  render() {
    if (!this.state.error) return this.props.children;
    return (
      <main
        role="alert"
        className="flex min-h-screen items-center justify-center bg-[#0D0B1E] px-6 text-center text-[#F5F3FF]"
      >
        <div className="dw-glass-card max-w-sm space-y-4 rounded-3xl p-6">
          <h1 className="text-lg font-bold">Algo deu errado</h1>
          <p className="text-sm text-[#A5A1C8]">
            O Devwolf encontrou um erro ao montar esta tela. Seus arquivos na Galeria e suas contas
            conectadas não foram afetados.
          </p>
          <div className="flex flex-col gap-2">
            <button
              type="button"
              onClick={this.retry}
              className="dw-btn-primary min-h-[44px] rounded-xl px-4 text-sm font-bold"
            >
              Tentar novamente
            </button>
            <button
              type="button"
              onClick={this.clearLocalCacheAndReload}
              className="min-h-[44px] rounded-xl border border-[#7C5CFF]/30 px-4 text-sm font-semibold text-[#C4B5FD]"
            >
              Limpar histórico local e recarregar
            </button>
          </div>
          <p className="text-xs text-[#7D75A8]">
            O histórico é reconstruído a partir da fila do aparelho ao reabrir o app.
          </p>
        </div>
      </main>
    );
  }
}
