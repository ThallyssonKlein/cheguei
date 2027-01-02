import React, { useCallback, useEffect, useState } from 'react';
import {
  AppState,
  BackHandler,
  KeyboardAvoidingView,
  StatusBar,
  Text,
  useColorScheme,
} from 'react-native';
import { SafeAreaProvider, SafeAreaView } from 'react-native-safe-area-context';
import NativeArrived, { type Reminder, type Spec } from './specs/NativeArrived';
import { missingStep, requestStep, type Step } from './src/permissions';
import { ReminderForm } from './src/ReminderForm';
import { ReminderList } from './src/ReminderList';
import { styles, useColors } from './src/theme';

function Home({ native }: { native: Spec }) {
  const [reminders, setReminders] = useState<Reminder[]>([]);
  const [step, setStep] = useState<Step | null>(null);
  const [error, setError] = useState<string | null>(null);
  // undefined: list; null: new reminder; Reminder: editing.
  const [editing, setEditing] = useState<Reminder | null | undefined>(
    undefined,
  );

  /** Runs a native action, shows the failure (if any) and reloads the list. */
  const run = useCallback(
    async (task: () => Promise<void>) => {
      try {
        await task();
        setError(null);
      } catch (e) {
        setError(e instanceof Error ? e.message : String(e));
      }
      setStep(await missingStep());
      setReminders(await native.listReminders());
    },
    [native],
  );

  useEffect(() => {
    // On launch, register everything again; on return, only what failed before.
    run(() => native.sync(true));
    const subscription = AppState.addEventListener('change', state => {
      if (state === 'active') {
        run(() => native.sync(false));
      }
    });
    return () => subscription.remove();
  }, [native, run]);

  useEffect(() => {
    if (editing === undefined) {
      return;
    }
    const subscription = BackHandler.addEventListener(
      'hardwareBackPress',
      () => {
        setEditing(undefined);
        return true;
      },
    );
    return () => subscription.remove();
  }, [editing]);

  if (editing !== undefined) {
    return (
      <ReminderForm
        native={native}
        initial={editing}
        onCancel={() => setEditing(undefined)}
        onSave={reminder => {
          setEditing(undefined);
          run(() => native.saveReminder(reminder));
        }}
      />
    );
  }

  return (
    <ReminderList
      reminders={reminders}
      step={step}
      error={error}
      onAllow={next =>
        run(async () => {
          await requestStep(next);
          await native.sync(true);
        })
      }
      onCreate={() => setEditing(null)}
      onEdit={setEditing}
      onToggle={(reminder, enabled) =>
        run(() => native.setReminderEnabled(reminder.id, enabled))
      }
      onDelete={reminder => run(() => native.deleteReminder(reminder.id))}
    />
  );
}

export default function App() {
  const colors = useColors();
  const scheme = useColorScheme();

  return (
    <SafeAreaProvider>
      <StatusBar
        barStyle={scheme === 'dark' ? 'light-content' : 'dark-content'}
      />
      <SafeAreaView
        style={[styles.flex, { backgroundColor: colors.background }]}
      >
        <KeyboardAvoidingView style={styles.flex} behavior="padding">
          {NativeArrived ? (
            <Home native={NativeArrived} />
          ) : (
            <Text style={[styles.content, { color: colors.text }]}>
              Arrived doesn't work on this platform yet. For now, it's Android
              only.
            </Text>
          )}
        </KeyboardAvoidingView>
      </SafeAreaView>
    </SafeAreaProvider>
  );
}
