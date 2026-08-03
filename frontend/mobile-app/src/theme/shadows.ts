import { colors } from './colors';

/**
 * HydroGuard elevation / shadow tokens.
 *
 * Platform-aware shadow styles for common UI surfaces.
 * Uses meaningful names instead of generic elevation levels.
 */

/** Reusable shadow style properties for React Native views. */
export type ShadowStyle = {
  shadowColor: string;
  shadowOffset: { width: number; height: number };
  shadowOpacity: number;
  shadowRadius: number;
  elevation: number;
};

/**
 * Named elevation styles mapped to HydroGuard UI patterns.
 *
 * - `card`   — sensor cards, device tiles, list items
 * - `button` — raised buttons, chips
 * - `modal`  — dialogs, bottom sheets
 * - `fab`    — floating action buttons
 * - `appBar` — top navigation bar
 */
export const shadows: Record<'card' | 'button' | 'modal' | 'fab' | 'appBar', ShadowStyle> = {
  card: {
    shadowColor: colors.shadow,
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.08,
    shadowRadius: 3,
    elevation: 2,
  },
  button: {
    shadowColor: colors.shadow,
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.12,
    shadowRadius: 2,
    elevation: 1,
  },
  modal: {
    shadowColor: colors.shadow,
    shadowOffset: { width: 0, height: 8 },
    shadowOpacity: 0.16,
    shadowRadius: 16,
    elevation: 8,
  },
  fab: {
    shadowColor: colors.shadow,
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.2,
    shadowRadius: 8,
    elevation: 6,
  },
  appBar: {
    shadowColor: colors.shadow,
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 4,
  },
};

export type Shadows = typeof shadows;
