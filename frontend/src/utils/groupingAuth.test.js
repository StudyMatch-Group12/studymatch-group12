import { groupingConfig, setGroupingCredentials } from './groupingAuth';

afterEach(() => setGroupingCredentials('', ''));

test('sends credentials only when set', () => {
    expect(groupingConfig()).toEqual({});
    setGroupingCredentials('docente', 'segredo');
    expect(groupingConfig().headers.Authorization).toBe(`Basic ${btoa('docente:segredo')}`);
    setGroupingCredentials('', '');
    expect(groupingConfig()).toEqual({});
});
