import React from 'react';
import { Alert, Pressable, ScrollView, Switch, Text, View } from 'react-native';
import type { Reminder } from '../specs/NativeArrived';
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
    return 'Paused';
  }
  return reminder.armed
    ? 'Active: alerts you when you get there'
    : 'Not active. Check permissions and location.';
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
    Alert.alert('Delete reminder', `Delete "${reminder.title}"?`, [
      { text: 'Cancel', style: 'cancel' },
      {
        text: 'Delete',
        style: 'destructive',
        onPress: () => props.onDelete(reminder),
      },
    ]);

  return (
    <ScrollView contentContainerStyle={styles.content}>
      <Text style={[styles.title, text]}>Arrived</Text>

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

      <Button label="New reminder" onPress={props.onCreate} primary />

      {reminders.length === 0 && (
        <Text style={muted}>
          No reminders yet. Create one to be notified when you arrive at an
          address.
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
              <Text style={muted}>{reminder.address}</Text>
            </Pressable>
            <Switch
              accessibilityLabel={`Enable ${reminder.title}`}
              value={reminder.enabled}
              onValueChange={enabled => props.onToggle(reminder, enabled)}
            />
          </View>
          <Text style={muted}>{status(reminder)}</Text>
          <View style={styles.row}>
            <Button label="Edit" onPress={() => props.onEdit(reminder)} />
            <Pressable onPress={() => confirmDelete(reminder)}>
              <Text style={[styles.buttonText, { color: colors.danger }]}>
                Delete
              </Text>
            </Pressable>
          </View>
        </View>
      ))}
    </ScrollView>
  );
}
