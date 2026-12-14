import { act } from 'react';
import { createRoot, type Root } from 'react-dom/client';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

const bridge = vi.hoisted(() => ({
  getWhatsAppStatuses: vi.fn(),
  getWhatsAppStatusThumbnail: vi.fn(),
  importWhatsAppStatus: vi.fn(),
  openMedia: vi.fn(),
  pickWhatsAppStatusesFolder: vi.fn(),
  getPlatformSessions: vi.fn(),
  getClipboardBubbleStatus: vi.fn(),
  getDiagnosticsReport: vi.fn(),
  getLocalEngineStatus: vi.fn(),
  getAppUpdateState: vi.fn(),
  onAppUpdateProgress: vi.fn(),
  shareMedia: vi.fn(),
}));

vi.mock('../services/nativeBridge', () => ({ nativeBridge: bridge }));

import { canRetry } from '../components/HistoryView';
import { SettingsView } from '../components/SettingsView';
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

describe('SettingsView Diagnóstico', () => {
  let container: HTMLDivElement;
  let root: Root;

  const baseSettings = {
    auto_download: false,
    default_quality: 'best' as const,
    notifications_enabled: true,
    data_saver: false,
    theme: 'dark' as const,
    clipboard_bubble_enabled: false,
    auto_update_engines: true,
    update_channel: 'stable' as const,
    include_prerelease_updates: true,
  };

  beforeEach(() => {
    vi.clearAllMocks();
    bridge.getPlatformSessions.mockResolvedValue({ sessions: [], vaultDegraded: false });
    bridge.getClipboardBubbleStatus.mockResolvedValue({ enabled: false, permissionGranted: false });
    bridge.getDiagnosticsReport.mockResolvedValue(null);
    bridge.getLocalEngineStatus.mockResolvedValue(null);
    bridge.getAppUpdateState.mockResolvedValue(null);
    bridge.onAppUpdateProgress.mockResolvedValue(() => undefined);
    bridge.shareMedia.mockResolvedValue(true);
    container = document.createElement('div');
    document.body.appendChild(container);
    root = createRoot(container);
  });

  afterEach(() => {
    act(() => root.unmount());
    container.remove();
  });

  async function openDiagnostics() {
    await act(async () => {
      root.render(
        <SettingsView
          settings={baseSettings}
          isNativeAndroid={false}
          latestJob={null}
          onUpdateSettings={vi.fn()}
        />,
      );
    });
    const toggle = Array.from(container.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Diagnóstico e Performance'),
    );
    expect(toggle).toBeTruthy();
    await act(async () => {
      toggle!.click();
    });
  }

  it('compartilha diagnóstico via navigator.share quando suportado e usa fallback para clipboard', async () => {
    const shareSpy = vi.fn().mockResolvedValue(undefined);
    const writeTextSpy = vi.fn().mockResolvedValue(undefined);
    Object.defineProperty(navigator, 'share', { configurable: true, value: shareSpy });
    Object.defineProperty(navigator, 'clipboard', {
      configurable: true,
      value: { writeText: writeTextSpy },
    });

    await openDiagnostics();
    const shareBtn = Array.from(container.querySelectorAll('button')).find((b) =>
      b.textContent?.includes('Compartilhar diagnóstico'),
    );
    expect(shareBtn).toBeTruthy();

    await act(async () => {
      shareBtn!.click();
    });
    expect(shareSpy).toHaveBeenCalledWith(
      expect.objectContaining({
        title: 'Diagnóstico Devwolf Downloader',
        text: expect.stringContaining('"app": "Devwolf Downloader"'),
      }),
    );

    // Sem navigator.share e com shareMedia retornando false, faz fallback para cópia
    Object.defineProperty(navigator, 'share', { configurable: true, value: undefined });
    bridge.shareMedia.mockResolvedValue(false);
    await act(async () => {
      shareBtn!.click();
    });
    expect(bridge.shareMedia).toHaveBeenCalledWith(
      expect.objectContaining({
        title: 'Diagnóstico Devwolf Downloader',
        text: expect.stringContaining('"app": "Devwolf Downloader"'),
      }),
    );
    expect(writeTextSpy).toHaveBeenCalled();
    expect(container.textContent).toContain('Log sanitizado copiado!');
  });
});
