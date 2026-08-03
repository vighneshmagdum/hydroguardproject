import { MD3LightTheme } from 'react-native-paper';

import { lightPaperColors } from './colors';
import { typography } from './typography';

/**
 * HydroGuard light theme for React Native Paper (Material Design 3).
 *
 * Assembles the complete Paper theme from design tokens defined in
 * `colors.ts` and `typography.ts`.
 */
export const lightTheme = {
  ...MD3LightTheme,
  dark: false,
  roundness: 12,
  colors: {
    ...MD3LightTheme.colors,
    ...lightPaperColors,
  },
  fonts: {
    ...MD3LightTheme.fonts,
    ...typography,
  },
};

export type LightTheme = typeof lightTheme;
