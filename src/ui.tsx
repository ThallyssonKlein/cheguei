import React from 'react';
import { Pressable, Text } from 'react-native';
import { styles, useColors } from './theme';

type Props = {
  label: string;
  onPress: () => void;
  primary?: boolean;
  disabled?: boolean;
};

export function Button({ label, onPress, primary, disabled }: Props) {
  const colors = useColors();
  return (
    <Pressable
      accessibilityRole="button"
      disabled={disabled}
      onPress={onPress}
      style={[
        styles.button,
        {
          backgroundColor: primary ? colors.primary : colors.card,
          borderColor: primary ? colors.primary : colors.border,
        },
        disabled && styles.disabled,
      ]}
    >
      <Text
        style={[
          styles.buttonText,
          { color: primary ? colors.onPrimary : colors.text },
        ]}
      >
        {label}
      </Text>
    </Pressable>
  );
}
