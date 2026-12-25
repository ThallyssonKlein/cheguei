import React from 'react';
import { Alert, Pressable, ScrollView, Switch, Text, View } from 'react-native';
import type { Reminder } from '../specs/NativeCheguei';
import type { Step } from './permissions';
import { styles, useColors } from './theme';
import { Button } from './ui';

type Props = {
  reminders: Reminder[];
  step: Step | null;
  error: string | null;
  onAllow: (step: Step) => void;
  onCreate: () => void;
  onEdit: (reminder: Reminder) => void;
  onToggle: (reminder: Reminder, enabled: boolean) => void;
  onDelete: (reminder: Reminder) => void;
};

function status(reminder: Reminder): string {
  if (!reminder.enabled) {
    return 'Pausado';
  }
  return reminder.armed
    ? 'Ativo: avisa na próxima vez que você chegar'
    : 'Não está ativo. Confira as permissões e a localização.';
}

export function ReminderList(props: Props) {
  const colors = useColors();
  const { reminders, step, error } = props;
  const text = { color: colors.text };
  const muted = { color: colors.muted };
  const card = [
    styles.card,
    { backgroundColor: colors.card, borderColor: colors.border },
  ];
  const warning = [
    styles.card,
    { backgroundColor: colors.warning, borderColor: colors.warning },
  ];

  const confirmDelete = (reminder: Reminder) =>
    Alert.alert('Excluir aviso', `Excluir "${reminder.title}"?`, [
      { text: 'Cancelar', style: 'cancel' },
      {
        text: 'Excluir',
        style: 'destructive',
        onPress: () => props.onDelete(reminder),
      },
    ]);

  return (
    <ScrollView contentContainerStyle={styles.content}>
      <Text style={[styles.title, text]}>Cheguei</Text>

      {step && (
        <View style={warning}>
          <Text style={{ color: colors.onWarning }}>{step.explanation}</Text>
          <Button
            label={step.action}
            onPress={() => props.onAllow(step)}
            primary
          />
        </View>
      )}
      {!step && error && (
        <View style={warning}>
          <Text style={{ color: colors.onWarning }}>{error}</Text>
        </View>
      )}

      <Button label="Novo aviso" onPress={props.onCreate} primary />

      {reminders.length === 0 && (
        <Text style={muted}>
          Nenhum aviso ainda. Crie um para ser notificado ao chegar num
          endereço.
        </Text>
      )}

      {reminders.map(reminder => (
        <View key={reminder.id} style={card}>
          <View style={styles.row}>
            <Pressable
              style={styles.flex}
              onPress={() => props.onEdit(reminder)}
            >
              <Text style={[styles.heading, text]}>{reminder.title}</Text>
              {reminder.message !== '' && (
                <Text style={text}>{reminder.message}</Text>
              )}
              <Text style={muted}>
                {reminder.address} · raio de {reminder.radius} m
              </Text>
            </Pressable>
            <Switch
              accessibilityLabel={`Ativar ${reminder.title}`}
              value={reminder.enabled}
              onValueChange={enabled => props.onToggle(reminder, enabled)}
            />
          </View>
          <Text style={muted}>{status(reminder)}</Text>
          <View style={styles.row}>
            <Button label="Editar" onPress={() => props.onEdit(reminder)} />
            <Pressable onPress={() => confirmDelete(reminder)}>
              <Text style={[styles.buttonText, { color: colors.danger }]}>
                Excluir
              </Text>
            </Pressable>
          </View>
        </View>
      ))}
    </ScrollView>
  );
}
