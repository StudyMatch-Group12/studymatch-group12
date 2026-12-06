import React, { useState } from 'react';
import { setGroupingCredentials } from '../utils/groupingAuth';

export default function GroupingCredentials() {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [saved, setSaved] = useState(false);

    const submit = event => {
        event.preventDefault();
        setGroupingCredentials(username.trim(), password);
        setPassword('');
        setSaved(Boolean(username.trim() && password));
    };

    return (
        <form onSubmit={submit} className="surface credentials-form">
            <h3>Autorização para criar e gerar</h3>
            <div className="credentials-fields">
            <div className="form-field">
            <label htmlFor="group-user">Utilizador</label>
            <input id="group-user" autoComplete="username" value={username} onChange={event => setUsername(event.target.value)} />
            </div>
            <div className="form-field">
            <label htmlFor="group-password">Palavra-passe</label>
            <input id="group-password" type="password" autoComplete="current-password" value={password} onChange={event => setPassword(event.target.value)} />
            </div>
            <button type="submit">Usar credenciais</button>
            </div>
            {saved && <p role="status" className="success-message">Credenciais definidas para esta sessão.</p>}
        </form>
    );
}
