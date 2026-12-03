import { act } from 'react';
import { createRoot, type Root } from 'react-dom/client';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

const bridge = vi.hoisted(() => ({
  getWhatsAppStatuses: vi.fn(),
  getWhatsAppStatusThumbnail: vi.fn(),
  importWhatsAppStatus: vi.fn(),
  openMedia: vi.fn(),
  pickWhatsAppStatusesFolder: vi.fn(),
}));

vi.mock('../services/nativeBridge', () => ({ nativeBridge: bridge }));

import { canRetry } from '../components/HistoryView';
import { WhatsAppStatusesView } from '../components/WhatsAppStatusesView';

describe('canRetry (Baixados)', () => {
  it('mostra "Tentar de novo" só para falhas, cancelamentos e downloads sem mídia', () => {
    expect(canRetry({ status: 'failed' }, 0, false)).toBe(true);
    expect(canRetry({ status: 'cancelled' }, 0, false)).toBe(true);
    expect(canRetry({ status: 'ready' }, 0, false)).toBe(true);
    expect(canRetry({ status: 'ready' }, 1, true)).toBe(true);
    expect(canRetry({ status: 'ready' }, 1, false)).toBe(false);
    expect(canRetry({ status: 'downloading' }, 0, false)).toBe(false);
    expect(canRetry({ status: 'queued' }, 0, false)).toBe(false);
  });
});

describe('WhatsApp Status', () => {
  let container: HTMLDivElement;
  let root: Root;
  const item = { uri: 'content://statuses/a.jpg', name: 'IMG-0001.jpg', mimeType: 'image/jpeg', sizeBytes: 2048 };

  beforeEach(() => {
    vi.clearAllMocks();
    bridge.getWhatsAppStatuses.mockResolvedValue({ linked: true, items: [item] });
    bridge.getWhatsAppStatusThumbnail.mockResolvedValue('data:image/jpeg;base64,AAAA');
    bridge.importWhatsAppStatus.mockResolvedValue({
      mediaUri: 'content://media/1',
      displayPath: 'Pictures/Devwolf Downloader',
      fileName: 'IMG-0001.jpg',
    });
    container = document.createElement('div');
    document.body.appendChild(container);
    root = createRoot(container);
  });

  afterEach(() => {
    act(() => root.unmount());
    container.remove();
  });

  async function render() {
    await act(async () => {
      root.render(<WhatsAppStatusesView />);
    });
    await act(async () => {
      await Promise.resolve();
    });
  }

  it('tocar na miniatura abre a prévia sem salvar', async () => {
    await render();
    const thumb = container.querySelector('button[aria-label="Ver prévia de IMG-0001.jpg"]') as HTMLButtonElement;
    expect(thumb).toBeTruthy();
    await act(async () => thumb.click());

    expect(bridge.importWhatsAppStatus).not.toHaveBeenCalled();
    const dialog = container.querySelector('dialog') as HTMLDialogElement;
    expect(dialog.hasAttribute('open')).toBe(true);
    expect(bridge.getWhatsAppStatusThumbnail).toHaveBeenCalledWith(item.uri, 1440);
  });

  it('o botão de baixar junto ao nome salva na Galeria', async () => {
    await render();
    const download = container.querySelector('button[aria-label="Baixar: IMG-0001.jpg"]') as HTMLButtonElement;
    expect(download).toBeTruthy();
    await act(async () => download.click());
    expect(bridge.importWhatsAppStatus).toHaveBeenCalledWith(item.uri, item.mimeType);
    expect(container.textContent).toContain('Salvo na Galeria');
  });
});
