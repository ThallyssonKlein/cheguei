import React, { useState } from 'react';
import {
  ActivityIndicator,
  Pressable,
  ScrollView,
  Text,
  TextInput,
  View,
} from 'react-native';
import type { Place, Reminder, Spec } from '../specs/NativeCheguei';
import { requestLocation } from './permissions';
import { styles, useColors } from './theme';
import { Button } from './ui';

const RADIUS_OPTIONS = [100, 150, 300, 500, 1000];

type Props = {
  native: Spec;
  initial: Reminder | null;
  onSave: (reminder: Reminder) => void;
  onCancel: () => void;
};

export function ReminderForm({ native, initial, onSave, onCancel }: Props) {
  const colors = useColors();
  const [title, setTitle] = useState(initial?.title ?? '');
  const [message, setMessage] = useState(initial?.message ?? '');
  const [radius, setRadius] = useState(initial?.radius ?? 150);
  const [place, setPlace] = useState<Place | null>(initial);
  const [query, setQuery] = useState('');
  const [results, setResults] = useState<Place[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const run = async (task: () => Promise<void>) => {
    setLoading(true);
    setError(null);
    try {
      await task();
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e));
    } finally {
      setLoading(false);
    }
  };

  const search = () => {
    if (!query.trim()) {
      return;
    }
    run(async () => {
      const found = await native.searchAddress(query.trim());
      setResults(found);
      if (found.length === 0) {
        setError(
          'Nenhum endereço encontrado. Inclua número, bairro ou cidade.',
        );
      }
    });
  };

  const useCurrent = () =>
    run(async () => {
      if (!(await requestLocation())) {
        setError('Sem permissão de localização precisa.');
        return;
      }
      setPlace(await native.getCurrentPlace());
      setResults([]);
    });

  const save = () => {
    if (!place) {
      return;
    }
    onSave({
      id: initial?.id ?? '',
      title: title.trim(),
      message: message.trim(),
      address: place.address,
      latitude: place.latitude,
      longitude: place.longitude,
      radius,
      enabled: initial?.enabled ?? true,
      armed: false,
    });
  };

  const text = { color: colors.text };
  const input = [
    styles.input,
    {
      color: colors.text,
      borderColor: colors.border,
      backgroundColor: colors.card,
    },
  ];

  return (
    <ScrollView
      contentContainerStyle={styles.content}
      keyboardShouldPersistTaps="handled"
    >
      <Text style={[styles.title, text]}>
        {initial ? 'Editar aviso' : 'Novo aviso'}
      </Text>

      <TextInput
        style={input}
        placeholder="Título (ex.: Comprar pão)"
        placeholderTextColor={colors.muted}
        value={title}
        onChangeText={setTitle}
      />
      <TextInput
        style={input}
        placeholder="Mensagem (opcional)"
        placeholderTextColor={colors.muted}
        value={message}
        onChangeText={setMessage}
        multiline
      />

      <Text style={[styles.heading, text]}>Endereço</Text>
      <TextInput
        style={input}
        placeholder="Rua, número, cidade"
        placeholderTextColor={colors.muted}
        value={query}
        onChangeText={setQuery}
        onSubmitEditing={search}
        returnKeyType="search"
      />
      <Button label="Buscar endereço" onPress={search} disabled={loading} />
      <Button
        label="Usar minha localização atual"
        onPress={useCurrent}
        disabled={loading}
      />
      {loading && <ActivityIndicator color={colors.primary} />}
      {error && <Text style={{ color: colors.danger }}>{error}</Text>}

      {results.map(result => (
        <Pressable
          key={`${result.latitude},${result.longitude},${result.address}`}
          style={[
            styles.card,
            { backgroundColor: colors.card, borderColor: colors.border },
          ]}
          onPress={() => {
            setPlace(result);
            setResults([]);
          }}
        >
          <Text style={text}>{result.address}</Text>
        </Pressable>
      ))}

      {place && (
        <View
          style={[
            styles.card,
            { backgroundColor: colors.card, borderColor: colors.primary },
          ]}
        >
          <Text style={[styles.heading, text]}>Local escolhido</Text>
          <Text style={text}>{place.address}</Text>
          <Text style={{ color: colors.muted }}>
            {place.latitude.toFixed(5)}, {place.longitude.toFixed(5)}
          </Text>
        </View>
      )}

      <Text style={[styles.heading, text]}>Raio</Text>
      <View style={styles.wrap}>
        {RADIUS_OPTIONS.map(option => (
          <Button
            key={option}
            label={`${option} m`}
            primary={option === radius}
            onPress={() => setRadius(option)}
          />
        ))}
      </View>

      <Button
        label="Salvar"
        onPress={save}
        primary
        disabled={!title.trim() || !place}
      />
      <Button label="Cancelar" onPress={onCancel} />
    </ScrollView>
  );
}
