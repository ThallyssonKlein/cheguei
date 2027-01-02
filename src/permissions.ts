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

// Order matters: Android only lets you ask for "all the time" after precise location.
const STEPS: Step[] = [
  {
    explanation:
      'To know when you arrive, the app needs your precise location.',
    action: 'Allow location',
    permissions: [
      PERMISSIONS.ACCESS_FINE_LOCATION,
      PERMISSIONS.ACCESS_COARSE_LOCATION,
    ],
  },
  ...(version >= 29
    ? [
        {
          explanation:
            'To alert you while the app is closed, choose "Allow all the time" on the next screen.',
          action: 'Allow all the time',
          permissions: [PERMISSIONS.ACCESS_BACKGROUND_LOCATION],
        },
      ]
    : []),
  ...(version >= 33
    ? [
        {
          explanation: 'Allow notifications to receive your reminders.',
          action: 'Allow notifications',
          permissions: [PERMISSIONS.POST_NOTIFICATIONS],
        },
      ]
    : []),
];

/** First step still missing, or null if everything is granted. */
export async function missingStep(): Promise<Step | null> {
  for (const step of STEPS) {
    // The first item of each step is the required one.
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
