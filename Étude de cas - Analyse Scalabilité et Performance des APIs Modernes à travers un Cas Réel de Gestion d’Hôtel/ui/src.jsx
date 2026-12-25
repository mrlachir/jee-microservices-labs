import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';

const fields = {
  clients: ['nom','prenom','telephone','email','notes'],
  chambres: ['numero','type','prix','disponible','notes'],
  reservations: ['clientId','chambreId','debut','fin','notes']
};
function App() {
  const [type, setType] = useState('clients');
  const [rows, setRows] = useState([]);
  const [form, setForm] = useState({});
  const [error, setError] = useState('');
  async function request(path, options) {
    const response = await fetch('/api/' + path, { ...options, headers: { 'Content-Type': 'application/json' } });
    if (!response.ok) throw new Error('HTTP ' + response.status + ' ' + (await response.text()));
    return response.status === 204 ? null : response.json();
  }
  async function refresh(t) { setRows(await request(t)); }
  useEffect(() => {
    let active = true;
    setRows([]); setForm({}); setError('');
    request(type).then(data => { if (active) setRows(data); }).catch(e => { if (active) setError(e.message); });
    return () => { active = false; };
  }, [type]);
  async function save(e) {
    e.preventDefault(); setError('');
    const payload = { ...form };
    if (type === 'chambres') payload.disponible ??= true;
    for (const key of ['prix','clientId','chambreId']) if (key in payload) payload[key] = Number(payload[key]);
    try {
      await request(type + (form.id ? '/' + form.id : ''), { method: form.id ? 'PUT' : 'POST', body: JSON.stringify(payload) });
      setForm({}); await refresh(type);
    } catch (e) { setError(e.message); }
  }
  async function remove(id) {
    setError('');
    try { await request(type + '/' + id, { method: 'DELETE' }); await refresh(type); }
    catch (e) { setError(e.message); }
  }
  return <main>
    <h1>Gestion d’hôtel</h1>
    <nav>{Object.keys(fields).map(t => <button key={t} onClick={() => setType(t)} aria-pressed={type===t}>{t}</button>)}</nav>
    {error && <p role="alert">{error}</p>}
    <form onSubmit={save}>
      <h2>{form.id ? 'Modifier' : 'Ajouter'}</h2>
      {fields[type].map(key => <label key={key}>{key}
        {key==='disponible' ? <input type="checkbox" checked={form.disponible ?? true} onChange={e => setForm({ ...form, disponible: e.target.checked })}/> : <input type={['prix','clientId','chambreId'].includes(key) ? 'number' : key==='email' ? 'email' : ['debut','fin'].includes(key) ? 'date' : 'text'}
          step={key==='prix' ? '0.01' : undefined} required={! ['notes','prenom','telephone','disponible'].includes(key)} value={form[key] ?? ''}
          onChange={e => setForm({ ...form, [key]: e.target.value })}/> }
      </label>)}
      <button>Enregistrer</button> <button type="button" onClick={() => setForm({})}>Annuler</button>
    </form>
    <h2>Liste</h2>
    <ul>{rows.map(row => <li key={row.id}><span>{row.id} · {fields[type].map(k => String(row[k] ?? '').slice(0,80)).join(' · ')}</span>
      <button onClick={() => setForm(row)}>Modifier</button> <button onClick={() => remove(row.id)}>Supprimer</button></li>)}</ul>
  </main>;
}
createRoot(document.getElementById('root')).render(<App/>);
