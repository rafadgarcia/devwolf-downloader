import type { UserSettings } from '../types/api';

const LOCAL_SETTINGS_KEY = 'devwolf_user_settings_v3';
const LEGACY_SETTINGS_KEY = 'devwolf_user_settings_v2';

export const DEFAULT_USER_SETTINGS: UserSettings = {
  auto_download: false,
  default_quality: 'best',
  data_saver: false,
  theme: 'dark',
  auto_update_engines: true,
  update_channel: 'stable',
  notifications_enabled: true,
  clipboard_bubble_enabled: false,
  include_prerelease_updates: true,
  max_concurrent_downloads: 2,
  gallery_album_name: 'Devwolf Downloader',
};

export function loadLocalSettings(): UserSettings {
  try {
    const raw =
      window.localStorage.getItem(LOCAL_SETTINGS_KEY) ??
      window.localStorage.getItem(LEGACY_SETTINGS_KEY);
    if (!raw) return { ...DEFAULT_USER_SETTINGS };
    const parsed = JSON.parse(raw) as Partial<UserSettings>;
    return {
      auto_download:
        typeof parsed.auto_download === 'boolean'
          ? parsed.auto_download
          : DEFAULT_USER_SETTINGS.auto_download,
      default_quality: parsed.default_quality ?? DEFAULT_USER_SETTINGS.default_quality,
      data_saver:
        typeof parsed.data_saver === 'boolean'
          ? parsed.data_saver
          : DEFAULT_USER_SETTINGS.data_saver,
      theme: parsed.theme === 'light' ? 'light' : 'dark',
      auto_update_engines:
        typeof parsed.auto_update_engines === 'boolean'
          ? parsed.auto_update_engines
          : DEFAULT_USER_SETTINGS.auto_update_engines,
      update_channel: parsed.update_channel === 'nightly' ? 'nightly' : 'stable',
      notifications_enabled:
        typeof parsed.notifications_enabled === 'boolean'
          ? parsed.notifications_enabled
          : DEFAULT_USER_SETTINGS.notifications_enabled,
      clipboard_bubble_enabled:
        typeof parsed.clipboard_bubble_enabled === 'boolean'
          ? parsed.clipboard_bubble_enabled
          : DEFAULT_USER_SETTINGS.clipboard_bubble_enabled,
      include_prerelease_updates:
        typeof parsed.include_prerelease_updates === 'boolean'
          ? parsed.include_prerelease_updates
          : DEFAULT_USER_SETTINGS.include_prerelease_updates,
      max_concurrent_downloads:
        typeof parsed.max_concurrent_downloads === 'number' &&
        parsed.max_concurrent_downloads >= 1 &&
        parsed.max_concurrent_downloads <= 3
          ? Math.round(parsed.max_concurrent_downloads)
          : DEFAULT_USER_SETTINGS.max_concurrent_downloads,
      gallery_album_name:
        typeof parsed.gallery_album_name === 'string' && parsed.gallery_album_name.trim().length > 0
          ? parsed.gallery_album_name.trim().slice(0, 48)
          : DEFAULT_USER_SETTINGS.gallery_album_name,
    };
  } catch {
    return { ...DEFAULT_USER_SETTINGS };
  }
}

export function saveLocalSettings(settings: UserSettings): void {
  try {
    window.localStorage.setItem(LOCAL_SETTINGS_KEY, JSON.stringify(settings));
  } catch {
    // Ignorar falha de localStorage
  }
}
