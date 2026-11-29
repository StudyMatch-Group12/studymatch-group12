import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import ExportGenerationButton from './ExportGenerationButton';
import { exportGroupGeneration } from '../services/api';

jest.mock('../services/api', () => ({ exportGroupGeneration: jest.fn() }));

const originalCreateObjectURL = URL.createObjectURL;
const originalRevokeObjectURL = URL.revokeObjectURL;

afterEach(() => {
    URL.createObjectURL = originalCreateObjectURL;
    URL.revokeObjectURL = originalRevokeObjectURL;
    jest.useRealTimers();
    jest.restoreAllMocks();
    jest.clearAllMocks();
});

test('downloads the selected generation and releases the temporary URL', async () => {
    jest.useFakeTimers();
    const blob = new Blob(['csv'], { type: 'text/csv' });
    exportGroupGeneration.mockResolvedValue({ data: blob });
    URL.createObjectURL = jest.fn(() => 'blob:csv');
    URL.revokeObjectURL = jest.fn();
    const click = jest.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(() => {});

    render(<ExportGenerationButton generationId={8} />);
    fireEvent.click(screen.getByRole('button', { name: 'Exportar CSV' }));

    await waitFor(() => expect(click).toHaveBeenCalledTimes(1));
    const link = click.mock.instances[0];
    expect(link.download).toBe('groups-8.csv');
    expect(link.getAttribute('href')).toBe('blob:csv');
    expect(exportGroupGeneration).toHaveBeenCalledWith(8);
    expect(URL.createObjectURL).toHaveBeenCalledWith(blob);
    expect(document.querySelector('a[download]')).not.toBeInTheDocument();
    expect(URL.revokeObjectURL).not.toHaveBeenCalled();
    jest.runOnlyPendingTimers();
    expect(URL.revokeObjectURL).toHaveBeenCalledWith('blob:csv');
});

test('blocks export while disabled and reports API errors', async () => {
    exportGroupGeneration.mockRejectedValue(new Error('offline'));
    const { rerender } = render(<ExportGenerationButton generationId={8} disabled />);
    fireEvent.click(screen.getByRole('button', { name: 'Exportar CSV' }));
    expect(exportGroupGeneration).not.toHaveBeenCalled();

    rerender(<ExportGenerationButton generationId={8} />);
    fireEvent.click(screen.getByRole('button', { name: 'Exportar CSV' }));
    expect(await screen.findByRole('alert')).toHaveTextContent('Não foi possível exportar');
    expect(screen.getByRole('button', { name: 'Exportar CSV' })).toBeEnabled();
});
