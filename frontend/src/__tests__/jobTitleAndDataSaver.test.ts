import { describe, expect, it } from 'vitest';
import { applyDataSaver } from '../utils/dataSaver';
import { getJobDisplayTitle } from '../utils/jobTitle';

describe('getJobDisplayTitle', () => {
  it('usa o título da mídia quando existe', () => {
    expect(getJobDisplayTitle({ title: '  Bolo de cenoura ', platform: 'pinterest' })).toBe('Bolo de cenoura');
  });

  it('gera nomes legíveis a partir do link em vez da URL crua', () => {
    const ig = (url: string) => getJobDisplayTitle({ platform: 'instagram', normalized_url: url });
    expect(ig('https://www.instagram.com/stories/alice/3002/')).toBe('Story de @alice');
    expect(ig('https://www.instagram.com/stories/highlights/123/')).toBe('Destaque do Instagram');
    expect(ig('https://www.instagram.com/reel/abc/')).toBe('Reel do Instagram');
    expect(ig('https://www.instagram.com/p/abc/')).toBe('Post do Instagram');
    expect(
      getJobDisplayTitle({ platform: 'youtube', normalized_url: 'https://www.youtube.com/post/Ugkx123' })
    ).toBe('Post do YouTube');
    expect(getJobDisplayTitle({ platform: 'reddit', title: 'null' })).toBe('Download de Reddit');
    expect(getJobDisplayTitle({ platform: 'desconhecida' })).toBe('Download de Devwolf');
  });
});

describe('applyDataSaver', () => {
  it('limita Melhor e 1080p a 720p só com a economia ligada', () => {
    expect(applyDataSaver('best', true)).toBe('720p');
    expect(applyDataSaver('1080p', true)).toBe('720p');
    expect(applyDataSaver('480p', true)).toBe('480p');
    expect(applyDataSaver('audio', true)).toBe('audio');
    expect(applyDataSaver('best', false)).toBe('best');
  });
});
