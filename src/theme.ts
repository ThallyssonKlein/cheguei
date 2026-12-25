import { StyleSheet, useColorScheme } from 'react-native';

const light = {
  background: '#f4f5f7',
  card: '#ffffff',
  text: '#16181d',
  muted: '#5f6673',
  border: '#d9dce2',
  primary: '#1f6feb',
  onPrimary: '#ffffff',
  warning: '#fff4ce',
  onWarning: '#5c4400',
  danger: '#c62828',
};

const dark: typeof light = {
  background: '#0f1115',
  card: '#1a1d23',
  text: '#eef0f4',
  muted: '#a0a7b4',
  border: '#303540',
  primary: '#4c8dff',
  onPrimary: '#08101f',
  warning: '#3a3115',
  onWarning: '#ffe08a',
  danger: '#ff7b72',
};

export type Colors = typeof light;

export function useColors(): Colors {
  return useColorScheme() === 'dark' ? dark : light;
}

export const styles = StyleSheet.create({
  flex: { flex: 1 },
  disabled: { opacity: 0.5 },
  content: { padding: 16, gap: 12 },
  title: { fontSize: 28, fontWeight: '700' },
  heading: { fontSize: 17, fontWeight: '600' },
  card: { borderRadius: 12, borderWidth: 1, padding: 14, gap: 6 },
  row: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  wrap: { flexDirection: 'row', flexWrap: 'wrap', gap: 8 },
  input: { borderWidth: 1, borderRadius: 10, padding: 12, fontSize: 16 },
  button: {
    borderRadius: 10,
    borderWidth: 1,
    paddingVertical: 12,
    paddingHorizontal: 16,
    alignItems: 'center',
  },
  buttonText: { fontSize: 16, fontWeight: '600' },
});
