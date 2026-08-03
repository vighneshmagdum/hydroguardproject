/**
 * HydroGuard spacing tokens.
 *
 * Based on an 8-point grid system for consistent layout rhythm.
 * Use these tokens instead of magic numbers in styles.
 */

/** Spacing scale aligned to an 8px base grid. */
export const spacing = {
  /** 4px — tight gaps, icon padding */
  xs: 4,
  /** 8px — compact spacing, inline elements */
  sm: 8,
  /** 16px — default padding, section gaps */
  md: 16,
  /** 24px — card padding, grouped sections */
  lg: 24,
  /** 32px — screen margins, large gaps */
  xl: 32,
  /** 48px — hero spacing, major section breaks */
  xxl: 48,
} as const;

export type Spacing = typeof spacing;

/** Spacing token keys for typed prop interfaces. */
export type SpacingKey = keyof Spacing;
