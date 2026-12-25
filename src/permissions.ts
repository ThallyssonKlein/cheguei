import {
  Linking,
  PermissionsAndroid,
  Platform,
  type Permission,
} from 'react-native';

const { PERMISSIONS, RESULTS } = PermissionsAndroid;

export type Step = {
  explanation: string;
  action: string;
  permissions: Permission[];
};

const version = Number(Platform.Version);

// A ordem importa: o Android só aceita pedir "o tempo todo" depois da localização precisa.
const STEPS: Step[] = [
  {
    explanation:
      'Para saber quando você chega, o app precisa da sua localização precisa.',
    action: 'Permitir localização',
    permissions: [
      PERMISSIONS.ACCESS_FINE_LOCATION,
      PERMISSIONS.ACCESS_COARSE_LOCATION,
    ],
  },
  ...(version >= 29
    ? [
        {
          explanation:
            'Para avisar com o app fechado, escolha "Permitir o tempo todo" na próxima tela.',
          action: 'Permitir o tempo todo',
          permissions: [PERMISSIONS.ACCESS_BACKGROUND_LOCATION],
        },
      ]
    : []),
  ...(version >= 33
    ? [
        {
          explanation: 'Permita notificações para receber os avisos.',
          action: 'Permitir notificações',
          permissions: [PERMISSIONS.POST_NOTIFICATIONS],
        },
      ]
    : []),
];

/** Primeiro passo que ainda falta, ou null se está tudo liberado. */
export async function missingStep(): Promise<Step | null> {
  for (const step of STEPS) {
    // O primeiro item de cada passo é o obrigatório.
    if (!(await PermissionsAndroid.check(step.permissions[0]))) {
      return step;
    }
  }
  return null;
}

export async function requestStep(step: Step): Promise<void> {
  const result = await PermissionsAndroid.requestMultiple(step.permissions);
  if (result[step.permissions[0]] === RESULTS.NEVER_ASK_AGAIN) {
    await Linking.openSettings();
  }
}

export async function requestLocation(): Promise<boolean> {
  await requestStep(STEPS[0]);
  return PermissionsAndroid.check(PERMISSIONS.ACCESS_FINE_LOCATION);
}
