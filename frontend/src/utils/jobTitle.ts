import type { PlatformId } from '../types/api';
import { PLATFORM_META } from './format';

interface TitleSource {
  title?: string | null;
  platform?: string | null;
  normalized_url?: string | null;
  original_url?: string | null;
}

function platformLabel(platform?: string | null): string {
  const id = (platform ?? '').toLowerCase();
  return id in PLATFORM_META ? PLATFORM_META[id as PlatformId].label : 'Devwolf';
}

/**
 * Título para exibir num card: o título da mídia quando existe; senão um nome legível a partir
 * do link (ex.: "Story de @alice", "Destaque do Instagram", "Post do Instagram") em vez da URL crua.
 */
export function getJobDisplayTitle(job: TitleSource): string {
  const title = job.title?.trim();
  if (title && title.toLowerCase() !== 'null') return title;

  const url = (job.normalized_url || job.original_url || '').trim();
  const platform = (job.platform ?? '').toLowerCase();
  let path = '';
  try {
    path = new URL(url).pathname;
  } catch {
    path = '';
  }

  if (platform === 'instagram') {
    const story = path.match(/^\/stories\/([a-z0-9._]+)(?:\/|$)/i)?.[1];
    if (story) {
      return story.toLowerCase() === 'highlights' ? 'Destaque do Instagram' : `Story de @${story}`;
    }
    if (/^\/(reel|reels)\//i.test(path)) return 'Reel do Instagram';
    if (/^\/(p|tv)\//i.test(path)) return 'Post do Instagram';
  }
  if (platform === 'youtube') {
    if (/^\/post\//i.test(path) || /\/(community|posts)\/?$/i.test(path)) return 'Post do YouTube';
    if (/^\/shorts\//i.test(path)) return 'YouTube Shorts';
  }
  return `Download de ${platformLabel(platform)}`;
}
