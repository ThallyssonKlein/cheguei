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

jest.mock('../specs/NativeCheguei', () => ({
  __esModule: true,
  default: {
    sync: jest.fn(() => Promise.resolve()),
    listReminders: jest.fn(() =>
      Promise.resolve([
        {
          id: '1',
          title: 'Comprar pão',
          message: '',
          address: 'Rua A, 10',
          latitude: 0,
          longitude: 0,
          radius: 150,
          enabled: true,
          armed: false,
        },
      ]),
    ),
  },
}));

test('lista o aviso e não o mostra como ativo sem a geofence registrada', async () => {
  let renderer!: ReactTestRenderer.ReactTestRenderer;
  await ReactTestRenderer.act(async () => {
    renderer = ReactTestRenderer.create(<App />);
  });

  const texts = renderer.root
    .findAllByType(Text)
    .map(node => [node.props.children].flat().join(''));

  expect(texts).toContain('Comprar pão');
  expect(texts).toContain(
    'Não está ativo. Confira as permissões e a localização.',
  );
});
