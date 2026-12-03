import type { QualityOption } from '../types/api';

/** Teto de resolução aplicado pela Economia de dados. */
export const DATA_SAVER_MAX_QUALITY: QualityOption = '720p';

/**
 * Com a Economia de dados ligada, "Melhor disponível" e 1080p viram 720p. Escolhas menores
 * (480p) e "Somente áudio" são mantidas.
 */
export function applyDataSaver(quality: QualityOption, dataSaver: boolean): QualityOption {
  if (!dataSaver) return quality;
  return quality === 'best' || quality === '1080p' ? DATA_SAVER_MAX_QUALITY : quality;
}
