import { useCallback, useEffect, useRef, useState } from 'react';
import {
  Check,
  Download,
  Film,
  FolderOpen,
  Image as ImageIcon,
  Loader2,
  Play,
  RefreshCw,
  X,
} from 'lucide-react';
import { nativeBridge, type WhatsAppStatusItem } from '../services/nativeBridge';
import { formatBytes } from '../utils/format';

/** Tamanho pedido ao Android para a prévia em tela cheia. */
const PREVIEW_SIZE = 1440;

function StatusThumbnail({ item }: { item: WhatsAppStatusItem }) {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const [visible, setVisible] = useState(false);
  const [thumbnail, setThumbnail] = useState<string | null>(null);
  const isVideo = item.mimeType.startsWith('video/');
  const Icon = isVideo ? Film : ImageIcon;

  useEffect(() => {
    const element = containerRef.current;
    if (!element) return;
    if (typeof IntersectionObserver === 'undefined') {
      setVisible(true);
      return;
    }
    const observer = new IntersectionObserver(([entry]) => {
      if (entry.isIntersecting) {
        setVisible(true);
        observer.disconnect();
      }
    }, { rootMargin: '160px' });
    observer.observe(element);
    return () => observer.disconnect();
  }, []);

  useEffect(() => {
    if (!visible) return;
    let cancelled = false;
    void nativeBridge.getWhatsAppStatusThumbnail(item.uri)
      .then((dataUrl) => { if (!cancelled) setThumbnail(dataUrl); })
      .catch(() => undefined);
    return () => { cancelled = true; };
  }, [item.uri, visible]);

  return (
    <div ref={containerRef} className="relative aspect-[3/4] w-full overflow-hidden bg-gradient-to-br from-[#362C63] to-[#120E29]">
      {thumbnail ? (
        <img src={thumbnail} alt={`Prévia de ${item.name}`} loading="lazy" className="h-full w-full object-cover" />
      ) : (
        <div className="flex h-full w-full items-center justify-center text-[#C4B5FF]">
          <Icon className="h-10 w-10 opacity-80" aria-hidden="true" />
        </div>
      )}
      {isVideo && <span className="absolute bottom-2 right-2 flex h-8 w-8 items-center justify-center rounded-full bg-black/65 text-white shadow" aria-hidden="true">
        <Play className="ml-0.5 h-4 w-4 fill-current" />
      </span>}
    </div>
  );
}

interface DownloadButtonProps {
  item: WhatsAppStatusItem;
  saving: boolean;
  saved: boolean;
  onSave: (item: WhatsAppStatusItem) => void;
  variant: 'icon' | 'full';
}

function DownloadButton({ item, saving, saved, onSave, variant }: DownloadButtonProps) {
  const label = saving ? 'Salvando…' : saved ? 'Salvo na Galeria' : 'Baixar';
  const icon = saving
    ? <Loader2 className="h-[18px] w-[18px] animate-spin" aria-hidden="true" />
    : saved
      ? <Check className="h-[18px] w-[18px] text-emerald-500" aria-hidden="true" />
      : <Download className="h-[18px] w-[18px]" aria-hidden="true" />;
  if (variant === 'icon') {
    return (
      <button
        type="button"
        disabled={saving}
        onClick={() => onSave(item)}
        aria-label={`${label}: ${item.name}`}
        title={label}
        className="inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-xl border border-[#7C5CFF]/25 bg-[#7C5CFF]/10 text-[#5E43F3] transition hover:bg-[#7C5CFF]/20 active:scale-95 disabled:opacity-60 dark:text-[#C4B5FF]"
      >
        {icon}
      </button>
    );
  }
  return (
    <button
      type="button"
      disabled={saving}
      onClick={() => onSave(item)}
      className="dw-btn-primary inline-flex min-h-[44px] shrink-0 items-center gap-2 rounded-xl px-4 text-sm font-semibold disabled:opacity-60"
    >
      {icon}
      <span>{label}</span>
    </button>
  );
}

interface StatusPreviewProps {
  item: WhatsAppStatusItem | null;
  saving: boolean;
  saved: boolean;
  onSave: (item: WhatsAppStatusItem) => void;
  onClose: () => void;
}

/**
 * Prévia em tela cheia (imagem ou primeiro quadro do vídeo). Nada é salvo ao abrir: o download só
 * acontece pelo botão Baixar. Usa <dialog>, que o botão Voltar do Android já fecha.
 */
function StatusPreview({ item, saving, saved, onSave, onClose }: StatusPreviewProps) {
  const dialogRef = useRef<HTMLDialogElement | null>(null);
  const [preview, setPreview] = useState<string | null>(null);
  const [failed, setFailed] = useState(false);
  const isVideo = item?.mimeType.startsWith('video/') ?? false;

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;
    if (item && !dialog.open) {
      if (typeof dialog.showModal === 'function') dialog.showModal();
      else dialog.setAttribute('open', '');
    } else if (!item && dialog.open) {
      dialog.close();
    }
  }, [item]);

  useEffect(() => {
    setPreview(null);
    setFailed(false);
    if (!item) return;
    let cancelled = false;
    void nativeBridge.getWhatsAppStatusThumbnail(item.uri, PREVIEW_SIZE)
      .then((dataUrl) => { if (!cancelled) setPreview(dataUrl); })
      .catch(() => { if (!cancelled) setFailed(true); });
    return () => { cancelled = true; };
  }, [item]);

  const playVideo = () => {
    if (!item) return;
    void nativeBridge.openMedia({ uri: item.uri, mimeType: item.mimeType }).catch(() => undefined);
  };

  return (
    <dialog
      ref={dialogRef}
      onClose={onClose}
      onClick={(event) => { if (event.target === dialogRef.current) dialogRef.current?.close(); }}
      aria-label={item ? `Prévia de ${item.name}` : 'Prévia do Status'}
      className="m-auto h-full max-h-none w-full max-w-none bg-transparent p-0 backdrop:bg-black/85"
    >
      {item && (
        <div className="flex h-full w-full flex-col">
          <div className="flex justify-end p-3">
            <button
              type="button"
              onClick={() => dialogRef.current?.close()}
              aria-label="Fechar prévia"
              className="inline-flex h-11 w-11 items-center justify-center rounded-full bg-white/10 text-white transition hover:bg-white/20"
            >
              <X className="h-5 w-5" aria-hidden="true" />
            </button>
          </div>

          <div className="relative flex min-h-0 flex-1 items-center justify-center px-3">
            {preview ? (
              <img src={preview} alt={`Prévia de ${item.name}`} className="max-h-full max-w-full rounded-2xl object-contain" />
            ) : failed ? (
              <p className="text-sm text-white/80">Não foi possível carregar a prévia.</p>
            ) : (
              <Loader2 className="h-8 w-8 animate-spin text-white/80" aria-hidden="true" />
            )}
            {isVideo && (
              <button
                type="button"
                onClick={playVideo}
                aria-label="Reproduzir vídeo"
                className="absolute left-1/2 top-1/2 flex h-16 w-16 -translate-x-1/2 -translate-y-1/2 items-center justify-center rounded-full border border-white/30 bg-black/55 text-white shadow-2xl backdrop-blur transition hover:bg-[#7C5CFF]/80"
              >
                <Play className="ml-1 h-7 w-7 fill-current" aria-hidden="true" />
              </button>
            )}
          </div>

          <div className="mt-3 flex items-center gap-3 border-t border-white/10 bg-[#0D0B1E]/90 px-4 py-3 pb-[max(0.75rem,env(safe-area-inset-bottom))]">
            <div className="min-w-0 flex-1">
              <p className="truncate text-sm font-semibold text-white">{item.name}</p>
              <p className="text-xs text-white/60">
                {isVideo ? 'Vídeo' : 'Foto'}
                {item.sizeBytes ? ` • ${formatBytes(item.sizeBytes)}` : ''}
              </p>
            </div>
            <DownloadButton item={item} saving={saving} saved={saved} onSave={onSave} variant="full" />
          </div>
        </div>
      )}
    </dialog>
  );
}

export function WhatsAppStatusesView() {
  const [items, setItems] = useState<WhatsAppStatusItem[]>([]);
  const [linked, setLinked] = useState(false);
  const [loading, setLoading] = useState(true);
  const [choosing, setChoosing] = useState(false);
  const [savingUri, setSavingUri] = useState<string | null>(null);
  const [saved, setSaved] = useState<Record<string, string>>({});
  const [previewItem, setPreviewItem] = useState<WhatsAppStatusItem | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const result = await nativeBridge.getWhatsAppStatuses();
      setLinked(result.linked);
      setItems(result.items);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Não foi possível ler a pasta de Status.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void refresh(); }, [refresh]);

  const chooseFolder = async (defaultLocation: boolean) => {
    setChoosing(true);
    setError(null);
    setNotice(null);
    try {
      const result = await nativeBridge.pickWhatsAppStatusesFolder(defaultLocation);
      if (!result.cancelled) {
        setLinked(true);
        setItems(result.items);
        setNotice(`Pasta vinculada. ${result.items.length} Status encontrados.`);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Não foi possível abrir a pasta de Status.');
    } finally {
      setChoosing(false);
    }
  };

  const save = useCallback(async (item: WhatsAppStatusItem) => {
    setSavingUri(item.uri);
    setError(null);
    setNotice(null);
    try {
      const result = await nativeBridge.importWhatsAppStatus(item.uri, item.mimeType);
      setSaved((current) => ({ ...current, [item.uri]: result.fileName }));
      setNotice(`${result.fileName} salvo em ${result.displayPath}.`);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Não foi possível salvar esta mídia.');
    } finally {
      setSavingUri(null);
    }
  }, []);

  return (
    <section className="space-y-4 pb-8" aria-label="WhatsApp Status">
      <div className="flex items-center justify-between gap-3">
        <div>
          <h2 className="text-base font-bold text-[#1E1940] dark:text-[#F5F3FF]">WhatsApp Status</h2>
          <p className="mt-1 text-xs text-[#5B5482] dark:text-[#A5A1C8]">Toque para ver a prévia. Use o botão de baixar para salvar na Galeria.</p>
        </div>
        {linked && <button type="button" onClick={() => void refresh()} disabled={loading}
          className="inline-flex min-h-[44px] items-center gap-2 rounded-xl px-3 text-xs font-semibold text-[#5E43F3] hover:bg-[#7C5CFF]/10 disabled:opacity-50 dark:text-[#C4B5FF]">
          <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin' : ''}`} aria-hidden="true" /> Atualizar
        </button>}
      </div>

      {error && <p role="alert" className="rounded-2xl border border-rose-500/30 bg-rose-500/10 p-3 text-sm text-rose-600 dark:text-rose-300">{error}</p>}
      {notice && <p role="status" className="rounded-2xl border border-[#7C5CFF]/25 bg-[#7C5CFF]/10 p-3 text-xs text-[#5E43F3] dark:text-[#C4B5FF]">{notice}</p>}

      {!linked && !loading && (
        <div className="dw-glass-card rounded-3xl p-5 text-center">
          <FolderOpen className="mx-auto h-9 w-9 text-[#7C5CFF]" aria-hidden="true" />
          <h3 className="mt-3 text-sm font-bold">Vincule a pasta de Status</h3>
          <p className="mx-auto mt-1 max-w-sm text-xs text-[#5B5482] dark:text-[#A5A1C8]">O Android pedirá para confirmar a pasta. Só aparecem Status que já foram carregados no aparelho.</p>
          <div className="mx-auto mt-4 grid max-w-sm gap-2 sm:grid-cols-2">
            <button type="button" disabled={choosing} onClick={() => void chooseFolder(true)} className="dw-btn-primary min-h-[46px] rounded-xl px-3 text-xs font-semibold disabled:opacity-50">{choosing ? 'Abrindo…' : 'Pasta padrão'}</button>
            <button type="button" disabled={choosing} onClick={() => void chooseFolder(false)} className="min-h-[46px] rounded-xl border border-[#7C5CFF]/30 px-3 text-xs font-semibold text-[#5E43F3] disabled:opacity-50 dark:text-[#C4B5FF]">Escolher pasta</button>
          </div>
        </div>
      )}

      {loading ? <div className="dw-glass-card rounded-3xl p-6 text-center text-sm text-[#5B5482] dark:text-[#A5A1C8]">Lendo pasta de Status…</div>
        : linked && items.length === 0 ? <div className="dw-glass-card rounded-3xl p-6 text-center text-sm text-[#5B5482] dark:text-[#A5A1C8]">Nenhum Status encontrado. Abra a mídia no WhatsApp e toque em Atualizar lista.</div>
          : linked && <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
            {items.map((item) => {
              const isVideo = item.mimeType.startsWith('video/');
              const isSaving = savingUri === item.uri;
              const isSaved = Boolean(saved[item.uri]);
              return (
                <div key={item.uri} className="dw-glass-card overflow-hidden rounded-3xl">
                  <button
                    type="button"
                    onClick={() => setPreviewItem(item)}
                    aria-label={`Ver prévia de ${item.name}`}
                    className="block w-full transition active:scale-[0.98]"
                  >
                    <StatusThumbnail item={item} />
                  </button>
                  <div className="flex items-center gap-2 px-3 py-2.5">
                    <div className="min-w-0 flex-1">
                      <p className="truncate text-xs font-semibold text-[#1E1940] dark:text-[#F5F3FF]">{item.name}</p>
                      <p className="text-[11px] text-[#5B5482] dark:text-[#A5A1C8]">
                        {isSaved ? 'Salvo na Galeria' : isVideo ? 'Vídeo' : 'Foto'}
                        {!isSaved && item.sizeBytes ? ` • ${formatBytes(item.sizeBytes)}` : ''}
                      </p>
                    </div>
                    <DownloadButton item={item} saving={isSaving} saved={isSaved} onSave={(it) => void save(it)} variant="icon" />
                  </div>
                </div>
              );
            })}
          </div>}

      <StatusPreview
        item={previewItem}
        saving={previewItem ? savingUri === previewItem.uri : false}
        saved={previewItem ? Boolean(saved[previewItem.uri]) : false}
        onSave={(it) => void save(it)}
        onClose={() => setPreviewItem(null)}
      />
    </section>
  );
}
