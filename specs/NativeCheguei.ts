import type { TurboModule } from 'react-native';
import { TurboModuleRegistry } from 'react-native';

export type Reminder = {
  id: string; // vazio ao criar
  title: string;
  message: string;
  address: string;
  latitude: number;
  longitude: number;
  radius: number; // metros
  enabled: boolean;
  armed: boolean; // true quando o Android aceitou a geofence
};

export type Place = {
  address: string;
  latitude: number;
  longitude: number;
};

export interface Spec extends TurboModule {
  listReminders(): Promise<Array<Reminder>>;
  saveReminder(reminder: Reminder): Promise<void>;
  setReminderEnabled(id: string, enabled: boolean): Promise<void>;
  deleteReminder(id: string): Promise<void>;
  sync(all: boolean): Promise<void>;
  searchAddress(query: string): Promise<Array<Place>>;
  getCurrentPlace(): Promise<Place>;
}

// null no iOS, onde o módulo ainda não foi implementado.
export default TurboModuleRegistry.get<Spec>('Cheguei');
