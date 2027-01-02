import React from 'react';
import { Text } from 'react-native';
import ReactTestRenderer from 'react-test-renderer';
import App from '../App';

jest.mock(
  'react-native-safe-area-context',
  () => require('react-native-safe-area-context/jest/mock').default,
);

jest.mock('../src/permissions', () => ({
  missingStep: jest.fn(() => Promise.resolve(null)),
}));

jest.mock('../specs/NativeArrived', () => ({
  __esModule: true,
  default: {
    sync: jest.fn(() => Promise.resolve()),
    listReminders: jest.fn(() =>
      Promise.resolve([
        {
          id: '1',
          title: 'Buy bread',
          message: '',
          address: '10 Main St',
          latitude: 0,
          longitude: 0,
          enabled: true,
          armed: false,
        },
      ]),
    ),
  },
}));

test('lists the reminder and does not show it as active without a registered geofence', async () => {
  let renderer!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(async () => {
    renderer = ReactTestRenderer.create(<App />);
  });

  const texts = renderer.root
    .findAllByType(Text)
    .map(node => [node.props.children].flat().join(''));

  expect(texts).toContain('Buy bread');
  expect(texts).toContain(
    'Not active. Check permissions and location.',
  );
});
