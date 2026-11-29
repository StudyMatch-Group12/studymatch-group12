import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import GroupResults from './GroupResults';
import { exportGroupGeneration, generateGroups, getGroupGeneration, getGroupGenerations, getStudentCompetencies } from '../services/api';

jest.mock('../services/api', () => ({
    exportGroupGeneration: jest.fn(),
    generateGroups: jest.fn(),
    getGroupGeneration: jest.fn(),
    getGroupGenerations: jest.fn(),
    getStudentCompetencies: jest.fn(),
}));

const generation = {
    id: 8, contextId: 2, contextName: 'Projeto', generatedAt: '2026-11-23T10:00:00',
    groups: [{ number: 1, members: [
        { id: 4, name: 'Ana', studentNumber: '123', course: 'Informática' },
    ] }],
};

beforeEach(() => getStudentCompetencies.mockResolvedValue({ data: [{ nome: 'Programação', nivel: 5 }] }));
afterEach(() => jest.clearAllMocks());

test('shows persisted groups and opens a student profile', async () => {
    getGroupGenerations.mockResolvedValue({ data: [generation] });
    const onSelectStudent = jest.fn();
    render(<GroupResults contextId={2} onSelectStudent={onSelectStudent} />);
    expect(await screen.findByText('Grupo 1')).toBeInTheDocument();
    expect(await screen.findByText(/Programação \(5\/5\)/)).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Ana (123)' }));
    expect(onSelectStudent).toHaveBeenCalledWith(4);
});

test('shows an empty state and can generate groups', async () => {
    getGroupGenerations.mockResolvedValue({ data: [] });
    generateGroups.mockResolvedValue({ data: generation });
    render(<GroupResults contextId={2} onSelectStudent={() => {}} />);
    expect(await screen.findByText('Ainda não existem gerações para este contexto.')).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Gerar grupos' }));
    expect(await screen.findByText('Grupo 1')).toBeInTheDocument();
    expect(generateGroups).toHaveBeenCalledWith(2);
});

test('reports loading errors', async () => {
    getGroupGenerations.mockRejectedValue(new Error('offline'));
    render(<GroupResults contextId={2} onSelectStudent={() => {}} />);
    expect(await screen.findByRole('alert')).toHaveTextContent('Não foi possível carregar as gerações.');
});

test('loads an older generation on selection', async () => {
    getGroupGenerations.mockResolvedValue({ data: [generation, { ...generation, id: 7 }] });
    getGroupGeneration.mockResolvedValue({ data: { ...generation, id: 7, groups: [] } });
    render(<GroupResults contextId={2} onSelectStudent={() => {}} />);
    fireEvent.click(await screen.findByRole('button', { name: /Geração #7/ }));
    await waitFor(() => expect(screen.getByText('Esta geração não contém grupos.')).toBeInTheDocument());
    expect(getGroupGeneration).toHaveBeenCalledWith(7);
});

test('exports the selected older generation and displays export errors', async () => {
    const older = { ...generation, id: 7, groups: [] };
    getGroupGenerations.mockResolvedValue({ data: [generation, older] });
    getGroupGeneration.mockResolvedValue({ data: older });
    exportGroupGeneration.mockRejectedValue(new Error('offline'));

    render(<GroupResults contextId={2} onSelectStudent={() => {}} />);
    fireEvent.click(await screen.findByRole('button', { name: /Geração #7/ }));
    await screen.findByText('Esta geração não contém grupos.');
    fireEvent.click(screen.getByRole('button', { name: 'Exportar CSV' }));

    expect(exportGroupGeneration).toHaveBeenCalledTimes(1);
    expect(exportGroupGeneration).toHaveBeenCalledWith(7);
    expect(await screen.findByRole('alert')).toHaveTextContent('Não foi possível exportar esta geração.');
});
