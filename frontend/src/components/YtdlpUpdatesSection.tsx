import { useEffect, useState } from 'react';
import { ArrowUpCircle, RefreshCw, RotateCcw } from 'lucide-react';
import { nativeBridge } from '../services/nativeBridge';
import type { LocalEngineStatus, UpdateChannel, UserSettings } from '../types/api';

interface YtdlpUpdatesSectionProps {
  settings: Pick<UserSettings, 'auto_update_engines' | 'update_channel'>;
  onUpdateSettings: (patch: Partial<UserSettings>) => Promise<void>;
}

export function YtdlpUpdatesSection({ settings, onUpdateSettings }: YtdlpUpdatesSectionProps) {
  const [status, setStatus] = useState<LocalEngineStatus | null>(null);
  const [action, setAction] = useState<'refresh' | 'update' | 'rollback' | 'settings' | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    let mounted = true;
    void nativeBridge.getLocalEngineStatus().then((result) => {
      if (mounted) setStatus(result);
    });
    return () => { mounted = false; };
  }, []);

  async function refreshStatus() {
    setAction('refresh');
    try {
      setStatus(await nativeBridge.getLocalEngineStatus());
    } finally {
      setAction(null);
    }
  }

  async function changeSetting(patch: Partial<YtdlpUpdatesSectionProps['settings']>) {
    setAction('settings');
    setMessage(null);
    try {
      await onUpdateSettings(patch);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Não foi possível salvar a configuração.');
    } finally {
      setAction(null);
    }
  }

  async function runEngineAction(nextAction: 'update' | 'rollback') {
    setAction(nextAction);
    setMessage(null);
    try {
      const result = nextAction === 'update'
        ? await nativeBridge.updateLocalEngine(settings.update_channel)
        : await nativeBridge.rollbackLocalEngine();
      setMessage(result.message || (nextAction === 'update' ? 'Verificação concluída.' : 'Versão anterior restaurada.'));
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Não foi possível concluir a operação do yt-dlp.');
    } finally {
      setStatus(await nativeBridge.getLocalEngineStatus());
      setAction(null);
    }
  }

  const busy = action !== null;
  const canUpdate = Boolean(status?.available && status.canUpdate && status.activeDownloads === 0);

  return (
    <section aria-labelledby="ytdlp-updates-title" className="dw-glass-card space-y-3 rounded-3xl p-4">
      <div className="flex items-center justify-between gap-3">
        <div>
          <h3 id="ytdlp-updates-title" className="text-sm font-bold text-[#1E1940] dark:text-[#F5F3FF]">
            Atualizações do yt-dlp
          </h3>
          <p className="text-xs text-[#5B5482] dark:text-[#A5A1C8]">
            {status ? `Versão instalada · ${status.ytdlpVersion || 'Indisponível'}` : 'Consultando versão instalada…'}
          </p>
        </div>
        <button
          type="button"
          aria-label="Recarregar estado do yt-dlp"
          disabled={busy || !status}
          onClick={() => void refreshStatus()}
          className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl text-[#5E43F3] hover:bg-[#7C5CFF]/10 disabled:opacity-45 dark:text-[#C4B5FD]"
        >
          <RefreshCw className={`h-4 w-4 ${action === 'refresh' ? 'animate-spin' : ''}`} aria-hidden="true" />
        </button>
      </div>

      <div className="flex items-center justify-between gap-3">
        <div>
          <p className="text-sm font-semibold text-[#1E1940] dark:text-[#F5F3FF]">Atualização automática</p>
          <p className="text-xs text-[#5B5482] dark:text-[#A5A1C8]">Verifica a cada 24 h, sem downloads ativos.</p>
        </div>
        <button
          type="button"
          role="switch"
          aria-label="Atualização automática do yt-dlp"
          aria-checked={settings.auto_update_engines}
          disabled={busy}
          onClick={() => void changeSetting({ auto_update_engines: !settings.auto_update_engines })}
          className={`min-h-[44px] min-w-[68px] rounded-xl px-3 text-xs font-bold transition disabled:opacity-45 ${
            settings.auto_update_engines
              ? 'dw-btn-primary'
              : 'border border-[#7C5CFF]/25 bg-[#7C5CFF]/10 text-[#5B5482] dark:text-[#A5A1C8]'
          }`}
        >
          {settings.auto_update_engines ? 'ON' : 'OFF'}
        </button>
      </div>

      <div className="flex items-center justify-between gap-3">
        <label htmlFor="ytdlp-update-channel" className="text-sm font-semibold text-[#1E1940] dark:text-[#F5F3FF]">
          Canal de atualização
        </label>
        <select
          id="ytdlp-update-channel"
          value={settings.update_channel}
          disabled={busy}
          onChange={(event) => void changeSetting({ update_channel: event.target.value as UpdateChannel })}
          className="min-h-[44px] rounded-xl border border-[#7C5CFF]/25 bg-white/80 px-3 text-xs font-medium text-[#1E1940] dark:bg-[#0D0B1E]/80 dark:text-[#E0DBFF]"
        >
          <option value="stable">Stable</option>
          <option value="nightly">Nightly</option>
        </select>
      </div>

      {status?.updateAvailable && status.latestYtdlpVersion && (
        <p className="text-xs text-[#5E43F3] dark:text-[#C4B5FD]">Versão disponível · {status.latestYtdlpVersion}</p>
      )}
      {status && status.activeDownloads > 0 && (
        <p className="text-xs text-amber-700 dark:text-amber-300">Aguarde os downloads ativos para atualizar ou restaurar o yt-dlp.</p>
      )}
      {status?.lastError && <p className="text-xs text-rose-600 dark:text-rose-300">{status.lastError}</p>}
      {message && <p role="status" className="text-xs text-[#5E43F3] dark:text-[#C4B5FD]">{message}</p>}

      <div className="flex flex-wrap gap-2">
        <button
          type="button"
          disabled={busy || !canUpdate}
          onClick={() => void runEngineAction('update')}
          className="dw-btn-primary inline-flex min-h-[44px] flex-1 items-center justify-center gap-1.5 rounded-2xl px-3 text-xs font-semibold disabled:opacity-45"
        >
          <ArrowUpCircle className="h-4 w-4 shrink-0" aria-hidden="true" />
          {action === 'update' ? 'Verificando…' : 'Verificar / Atualizar'}
        </button>
        {status?.previousVersion && (
          <button
            type="button"
            disabled={busy || !canUpdate}
            onClick={() => void runEngineAction('rollback')}
            className="inline-flex min-h-[44px] items-center justify-center gap-1.5 rounded-2xl border border-[#7C5CFF]/25 px-3 text-xs font-medium text-[#4C3F91] disabled:opacity-45 dark:text-[#E0DBFF]"
          >
            <RotateCcw className="h-4 w-4 shrink-0" aria-hidden="true" />
            {action === 'rollback' ? 'Restaurando…' : 'Restaurar versão anterior'}
          </button>
        )}
      </div>
    </section>
  );
}
