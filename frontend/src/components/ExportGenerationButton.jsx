import React, { useState } from 'react';
import { exportGroupGeneration } from '../services/api';

export default function ExportGenerationButton({ generationId, disabled = false }) {
    const [exporting, setExporting] = useState(false);
    const [error, setError] = useState('');

    const download = async () => {
        setExporting(true);
        setError('');
        try {
            const { data } = await exportGroupGeneration(generationId);
            const url = URL.createObjectURL(data);
            const link = document.createElement('a');
            try {
                link.href = url;
                link.download = `groups-${generationId}.csv`;
                document.body.appendChild(link);
                link.click();
            } finally {
                link.remove();
                // Allow the browser to start the download before releasing the Blob.
                setTimeout(() => URL.revokeObjectURL(url), 1000);
            }
        } catch {
            setError('Não foi possível exportar esta geração.');
        } finally {
            setExporting(false);
        }
    };

    return (
        <>
            <button type="button" disabled={disabled || exporting} onClick={download}>
                {exporting ? 'A exportar…' : 'Exportar CSV'}
            </button>
            {error && <p role="alert">{error}</p>}
        </>
    );
}
