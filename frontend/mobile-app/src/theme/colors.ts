/**
 * HydroGuard color tokens.
 *
 * Single source of truth for all brand and semantic colors.
 * Do not hardcode color values outside this file.
 */

/** Core brand and semantic color palette for HydroGuard. */
export const colors = {
  /** Primary brand green — irrigation, nature, trust */
  primary: '#2E7D32',
  /** Secondary green — growth, vitality */
  secondary: '#4CAF50',
  /** Accent blue — technology, water, connectivity */
  accent: '#2196F3',
  /** Positive states — healthy soil moisture, successful actions */
  success: '#43A047',
  /** Caution states — low water, threshold warnings */
  warning: '#FB8C00',
  /** Error states — device faults, validation failures */
  error: '#D32F2F',
  /** App background — soft neutral canvas */
  background: '#F8F9FA',
  /** Card and panel surfaces */
  surface: '#FFFFFF',
  /** High-emphasis text */
  textPrimary: '#212121',
  /** Medium-emphasis text, captions, hints */
  textSecondary: '#616161',
  /** Borders, separators, dividers */
  divider: '#E0E0E0',
  /** Content on primary-colored surfaces */
  onPrimary: '#FFFFFF',
  /** Content on secondary-colored surfaces */
  onSecondary: '#FFFFFF',
  /** Content on accent-colored surfaces */
  onAccent: '#FFFFFF',
  /** Content on error-colored surfaces */
  onError: '#FFFFFF',
  /** Shadow tint for elevation styles */
  shadow: '#000000',
} as const;

export type Colors = typeof colors;

/**
 * Material Design 3 semantic color roles for React Native Paper (light mode).
 *
 * Derived from brand tokens above. Consumed by `theme.ts` when assembling
 * the Paper theme — not intended for direct use in components.
 */
export const lightPaperColors = {
  primary: colors.primary,
  onPrimary: colors.onPrimary,
  primaryContainer: '#C8E6C9',
  onPrimaryContainer: '#1B5E20',

  secondary: colors.secondary,
  onSecondary: colors.onSecondary,
  secondaryContainer: '#E8F5E9',
  onSecondaryContainer: '#1B5E20',

  tertiary: colors.accent,
  onTertiary: colors.onAccent,
  tertiaryContainer: '#E3F2FD',
  onTertiaryContainer: '#0D47A1',

  error: colors.error,
  onError: colors.onError,
  errorContainer: '#FFEBEE',
  onErrorContainer: '#B71C1C',

  background: colors.background,
  onBackground: colors.textPrimary,

  surface: colors.surface,
  onSurface: colors.textPrimary,

  surfaceVariant: '#F1F3F4',
  onSurfaceVariant: colors.textSecondary,

  outline: colors.divider,
  outlineVariant: '#EEEEEE',

  shadow: colors.shadow,
  scrim: 'rgba(0, 0, 0, 0.32)',
  backdrop: 'rgba(0, 0, 0, 0.5)',

  inverseSurface: '#2F3033',
  inverseOnSurface: '#F1F0F4',
  inversePrimary: '#A5D6A7',

  elevation: {
    level0: 'transparent',
    level1: colors.surface,
    level2: colors.surface,
    level3: colors.surface,
    level4: colors.surface,
    level5: colors.surface,
  },

  surfaceDisabled: 'rgba(33, 33, 33, 0.12)',
  onSurfaceDisabled: 'rgba(33, 33, 33, 0.38)',

  /** HydroGuard-specific semantic extensions beyond MD3 defaults */
  success: colors.success,
  warning: colors.warning,
  accent: colors.accent,
  textPrimary: colors.textPrimary,
  textSecondary: colors.textSecondary,
  divider: colors.divider,
} as const;
