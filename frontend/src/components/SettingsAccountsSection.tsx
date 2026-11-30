import { KeyRound, LogIn, LogOut } from 'lucide-react';
import type { PlatformSessionInfo } from '../types/api';

export type ManagedAccountPlatform = 'instagram' | 'reddit' | 'threads';

const ACCOUNT_PLATFORMS: Array<{ id: ManagedAccountPlatform; label: string }> = [
  { id: 'instagram', label: 'Instagram' },
  { id: 'reddit', label: 'Reddit' },
  { id: 'threads', label: 'Threads' },
];

interface SettingsAccountsSectionProps {
  sessions: PlatformSessionInfo[];
  vaultDegraded: boolean;
  focusAccountPlatform?: string | null;
  isNativeAndroid: boolean;
  handleConnectPlatform: (platform: ManagedAccountPlatform) => Promise<void>;
  handleRevokePlatformSession: (platform: ManagedAccountPlatform, label: string) => Promise<void>;
}

export function SettingsAccountsSection({
  sessions,
  vaultDegraded,
  focusAccountPlatform,
  isNativeAndroid,
  handleConnectPlatform,
  handleRevokePlatformSession,
}: SettingsAccountsSectionProps) {
  return (
    <section id="contas-e-sessoes" className="dw-glass-card space-y-3 rounded-3xl p-4">
      <div className="flex items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <KeyRound className="h-4 w-4 text-[#7C5CFF] dark:text-[#A78BFA]" aria-hidden="true" />
          <h3 className="text-sm font-bold text-[#1E1940] dark:text-[#F5F3FF]">
            Contas e Sessões
          </h3>
        </div>
        <span className="rounded-lg bg-[#7C5CFF]/15 px-2 py-0.5 text-[11px] font-medium text-[#5E43F3] dark:text-[#C4B5FD]">
          {vaultDegraded ? 'Sessão temporária' : 'Cofre criptografado'}
        </span>
      </div>

      <p className="text-xs text-[#5B5482] dark:text-[#A5A1C8]">Mídias públicas não exigem login.</p>

      {vaultDegraded && (
        <p
          role="status"
          className="rounded-xl border border-amber-500/30 bg-amber-500/10 p-3 text-xs text-amber-700 dark:text-amber-300"
        >
          O cofre criptografado está indisponível neste aparelho. As sessões serão perdidas ao
          encerrar o app.
        </p>
      )}

      <div className="space-y-3">
        {ACCOUNT_PLATFORMS.map((account) => {
          const session = sessions.find((s) => s.platform === account.id);
          const connected = Boolean(session?.configured);
          const isFocused = focusAccountPlatform === account.id;
          return (
            <div
              key={account.id}
              id={`session-card-${account.id}`}
              className={`rounded-2xl border p-3.5 transition ${
                isFocused ? 'border-[#7C5CFF] bg-[#7C5CFF]/10' : 'dw-glass-subtle'
              }`}
            >
              <div className="flex items-center justify-between gap-2">
                <p className="text-sm font-semibold text-[#1E1940] dark:text-[#F5F3FF]">
                  {account.label}
                </p>
                <span
                  className={`rounded-lg px-2 py-0.5 text-[11px] font-semibold ${
                    connected
                      ? 'bg-[#7C5CFF]/20 text-[#5E43F3] dark:text-[#C4B5FD]'
                      : 'bg-[#7C5CFF]/10 text-[#5B5482] dark:text-[#A5A1C8]'
                  }`}
                >
                  {connected ? 'Conectado' : 'Não conectado'}
                </span>
              </div>

              <div className={`mt-3 grid gap-2 ${connected ? 'grid-cols-2' : 'grid-cols-1'}`}>
                <button
                  type="button"
                  disabled={!isNativeAndroid}
                  onClick={() => void handleConnectPlatform(account.id)}
                  className="dw-btn-primary inline-flex min-h-[42px] min-w-0 items-center justify-center gap-1.5 whitespace-nowrap rounded-xl px-2 text-xs font-semibold transition disabled:cursor-not-allowed disabled:opacity-45 sm:px-3"
                >
                  <LogIn className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>Conectar</span>
                </button>

                {connected && (
                  <button
                    type="button"
                    onClick={() => void handleRevokePlatformSession(account.id, account.label)}
                    className="inline-flex min-h-[42px] min-w-0 items-center justify-center gap-1.5 whitespace-nowrap rounded-xl border border-rose-500/30 bg-rose-500/10 px-2 text-xs font-semibold text-rose-600 transition hover:bg-rose-500/20 dark:text-rose-300 sm:px-3"
                  >
                    <LogOut className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>Logout</span>
                  </button>
                )}
              </div>
            </div>
          );
        })}
      </div>
    </section>
  );
}
