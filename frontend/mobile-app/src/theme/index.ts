/**
 * HydroGuard Theme Engine — public API.
 *
 * Import design tokens and the assembled Paper theme from this module.
 *
 * @example
 * import { lightTheme, colors, spacing, typography, shadows } from './src/theme';
 */

export { colors } from './colors';
export type { Colors } from './colors';

export { spacing } from './spacing';
export type { Spacing, SpacingKey } from './spacing';

export { typography } from './typography';
export type { Typography, TypographyVariant } from './typography';

export { shadows } from './shadows';
export type { ShadowStyle, Shadows } from './shadows';

export { lightTheme } from './theme';
export type { LightTheme } from './theme';
