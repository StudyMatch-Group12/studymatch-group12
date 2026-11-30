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
        <form onSubmit={submit}>
            <h3>Autorização para criar e gerar</h3>
            <label htmlFor="group-user">Utilizador</label>
            <input id="group-user" value={username} onChange={event => setUsername(event.target.value)} />
            <label htmlFor="group-password">Palavra-passe</label>
            <input id="group-password" type="password" value={password} onChange={event => setPassword(event.target.value)} />
            <button type="submit">Usar credenciais</button>
            {saved && <p role="status">Credenciais definidas para esta sessão.</p>}
        </form>
    );
}
