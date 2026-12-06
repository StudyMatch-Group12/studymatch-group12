import React from 'react';

export default function StudentCard({ student }) {
    if (!student) return <p>Nenhum estudante selecionado.</p>;

    return (
        <div className="surface student-card">
            <h3>{student.name || 'Estudante sem nome'}</h3>
            <p><strong>Número de Estudante:</strong> {student.number || 'N/A'}</p>
            <p><strong>Curso:</strong> {student.degree || 'N/A'}</p>
        </div>
    );
}
