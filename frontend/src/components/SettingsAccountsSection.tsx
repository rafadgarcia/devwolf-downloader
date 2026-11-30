import type { Dispatch, SetStateAction } from 'react';
import { KeyRound, LogIn, ShieldCheck, Trash2 } from 'lucide-react';
import type { PlatformSessionInfo } from '../types/api';
import { formatDateTime } from '../utils/format';

export type ManagedAccountPlatform = 'instagram' | 'reddit' | 'threads';

const ACCOUNT_PLATFORMS: Array<{
  id: ManagedAccountPlatform;
  label: string;
  description: string;
  cookiePlaceholder: string;
}> = [
  {
    id: 'instagram',
    label: 'Instagram',
    description:
      'Necessária para Stories e destaques, e recomendada para fotos e carrosséis (o Instagram costuma bloquear esses posts sem login). A sessão fica salva e criptografada no aparelho.',
    cookiePlaceholder: 'sessionid=...; csrftoken=...',
  },
  {
    id: 'reddit',
    label: 'Reddit',
    description:
      'Entre na sua conta para baixar mídias que exigem sessão autenticada. A sessão fica salva e criptografada no aparelho.',
    cookiePlaceholder: 'reddit_session=...; token_v2=...',
  },
  {
    id: 'threads',
    label: 'Threads',
    description:
      'Entre na sua conta para baixar mídias que exigem sessão autenticada. A sessão fica salva e criptografada no aparelho.',
    cookiePlaceholder: 'sessionid=...; csrftoken=...',
  },
];

interface SettingsAccountsSectionProps {
  sessions: PlatformSessionInfo[];
  vaultDegraded: boolean;
  focusAccountPlatform?: string | null;
  isNativeAndroid: boolean;
  manualOpenFor: ManagedAccountPlatform | null;
  manualCookies: Record<ManagedAccountPlatform, string>;
  setManualOpenFor: Dispatch<SetStateAction<ManagedAccountPlatform | null>>;
  setManualCookies: Dispatch<SetStateAction<Record<ManagedAccountPlatform, string>>>;
  handleConnectPlatform: (platform: ManagedAccountPlatform) => Promise<void>;
  handleRevokePlatformSession: (platform: ManagedAccountPlatform, label: string) => Promise<void>;
  handleSaveManualCookie: (platform: ManagedAccountPlatform) => Promise<void>;
}

export function SettingsAccountsSection({
  sessions,
  vaultDegraded,
  focusAccountPlatform,
  isNativeAndroid,
  manualOpenFor,
  manualCookies,
  setManualOpenFor,
  setManualCookies,
  handleConnectPlatform,
  handleRevokePlatformSession,
  handleSaveManualCookie,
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

      <p className="flex items-start gap-1.5 text-xs text-[#5B5482] dark:text-[#A5A1C8]">
        <ShieldCheck
          className="mt-0.5 h-3.5 w-3.5 shrink-0 text-[#7C5CFF] dark:text-[#A78BFA]"
          aria-hidden="true"
        />
        <span>
          Mídias públicas não exigem login. Quando uma plataforma exigir sessão autenticada,
          conecte a conta correspondente abaixo. {vaultDegraded
            ? 'O cofre está indisponível. As sessões serão perdidas ao encerrar o app.'
            : 'Cookies e sessões ficam criptografados no aparelho e isolados por plataforma.'}
        </span>
      </p>

      <div className="space-y-3">
        {ACCOUNT_PLATFORMS.map((account) => {
          const session = sessions.find((s) => s.platform === account.id);
          const connected = Boolean(session?.configured);
          const isFocused = focusAccountPlatform === account.id;
          const authMethodLabel =
            session?.authType === 'oauth_token'
              ? 'OAuth2 PKCE'
              : session?.authType === 'webview_cookie'
              ? 'WebView'
              : 'Cookie manual';

          return (
            <div
              key={account.id}
              id={`session-card-${account.id}`}
              className={`rounded-2xl border p-3.5 transition ${
                isFocused
                  ? 'border-[#7C5CFF] bg-[#7C5CFF]/10'
                  : 'dw-glass-subtle'
              }`}
            >
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div>
                  <p className="text-sm font-semibold text-[#1E1940] dark:text-[#F5F3FF]">
                    {account.label}
                  </p>
                  <p className="text-[11px] text-[#5B5482] dark:text-[#A5A1C8]">
                    {account.description}
                  </p>
                </div>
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

              {connected && (
                <p className="mt-2 text-[11px] text-[#5B5482] dark:text-[#A5A1C8]">
                  Método:{' '}
                  <span className="font-medium text-[#1E1940] dark:text-[#F5F3FF]">
                    {authMethodLabel}
                  </span>
                  {session?.username ? ` • /u/${session.username}` : ''}
                  {session?.updatedAt ? ` • Atualizado: ${formatDateTime(session.updatedAt)}` : ''}
                </p>
              )}

              <div className="mt-3 flex flex-wrap gap-2">
                <button
                  type="button"
                  disabled={!isNativeAndroid}
                  onClick={() => void handleConnectPlatform(account.id)}
                  className="dw-btn-primary inline-flex min-h-[42px] flex-1 items-center justify-center gap-1.5 rounded-xl px-3.5 text-xs font-semibold transition disabled:cursor-not-allowed disabled:opacity-45"
                >
                  <LogIn className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>Conectar {account.label}</span>
                </button>

                {connected && (
                  <button
                    type="button"
                    onClick={() => void handleRevokePlatformSession(account.id, account.label)}
                    className="inline-flex min-h-[42px] items-center justify-center gap-1.5 rounded-xl border border-rose-500/30 bg-rose-500/10 px-3 text-xs font-semibold text-rose-600 transition hover:bg-rose-500/20 dark:text-rose-300"
                  >
                    <Trash2 className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>Encerrar e excluir sessão</span>
                  </button>
                )}
              </div>

              {isNativeAndroid && (
                <div className="mt-2">
                  <button
                    type="button"
                    onClick={() =>
                      setManualOpenFor((cur) => (cur === account.id ? null : account.id))
                    }
                    className="text-[11px] font-medium text-[#5B5482] underline-offset-2 hover:underline dark:text-[#A5A1C8]"
                  >
                    {manualOpenFor === account.id
                      ? 'Ocultar entrada manual'
                      : 'Inserir cookie manualmente (opcional)'}
                  </button>

                  {manualOpenFor === account.id && (
                    <div className="mt-2 flex gap-2">
                      <input
                        type="password"
                        aria-label={`Cookie de sessão do ${account.label}`}
                        placeholder={account.cookiePlaceholder}
                        value={manualCookies[account.id]}
                        onChange={(e) =>
                          setManualCookies((prev) => ({
                            ...prev,
                            [account.id]: e.target.value,
                          }))
                        }
                        className="min-h-[40px] flex-1 rounded-xl border border-[#7C5CFF]/25 bg-white px-3 text-xs text-[#1E1940] outline-none focus:border-[#7C5CFF] dark:bg-[#0D0B1E] dark:text-[#F5F3FF]"
                      />
                      <button
                        type="button"
                        onClick={() => void handleSaveManualCookie(account.id)}
                        className="min-h-[40px] rounded-xl border border-[#7C5CFF]/25 bg-[#7C5CFF]/15 px-3 text-xs font-semibold text-[#5E43F3] transition hover:bg-[#7C5CFF]/25 dark:text-[#C4B5FD]"
                      >
                        Salvar
                      </button>
                    </div>
                  )}
                </div>
              )}
            </div>
          );
        })}
      </div>
    </section>
  );
}
