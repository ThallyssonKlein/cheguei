import type { TurboModule } from 'react-native';
import { TurboModuleRegistry } from 'react-native';

export type Reminder = {
  id: string; // empty when creating
  title: string;
  message: string;
  address: string;
  latitude: number;
  longitude: number;
  enabled: boolean;
  armed: boolean; // true once Android has accepted the geofence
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

// null on iOS, where the module isn't implemented yet.
export default TurboModuleRegistry.get<Spec>('Arrived');
