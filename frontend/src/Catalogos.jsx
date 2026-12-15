import { useEffect, useState } from 'react';
import { api } from './api.js';

export default function Catalogos({ auth, alCambiar }) {
  const [programas, setProgramas] = useState([]);
  const [convocatorias, setConvocatorias] = useState([]);
  const [nombre, setNombre] = useState('');
  const [conv, setConv] = useState({ nombre: '', fechaInicio: '', fechaFin: '' });
  const [error, setError] = useState('');

  const cargar = () => {
    api('/admin/programas', { auth }).then(setProgramas).catch((e) => setError(e.message));
    api('/admin/convocatorias', { auth }).then(setConvocatorias).catch((e) => setError(e.message));
  };
  useEffect(cargar, [auth]);

  async function guardar(ruta, body, method = 'POST') {
    try {
      await api(ruta, { auth, method, body });
      setError('');
      cargar();
      alCambiar();
      return true;
    } catch (e) {
      setError(e.message);
      return false;
    }
  }

  return (
    <section className="tarjeta catalogos">
      {error && <p className="error">{error}</p>}
      <div>
        <h2>Programas de estudios</h2>
        <ul>
          {programas.map((p) => (
            <li key={p.id}>
              <span>{p.nombre}</span>
              <button className="secundario" onClick={() => guardar(`/admin/programas/${p.id}`, { ...p, estado: !p.estado }, 'PUT')}>
                {p.estado ? 'Desactivar' : 'Activar'}
              </button>
            </li>
          ))}
        </ul>
        <form className="barra" onSubmit={async (e) => { e.preventDefault(); if (await guardar('/admin/programas', { nombre })) setNombre(''); }}>
          <input aria-label="Nuevo programa" placeholder="Nuevo programa" required value={nombre} onChange={(e) => setNombre(e.target.value)} />
          <button>Agregar</button>
        </form>
      </div>
      <div>
        <h2>Convocatorias</h2>
        <ul>
          {convocatorias.map((c) => (
            <li key={c.id}>
              <span>{c.nombre} ({c.fechaInicio} a {c.fechaFin})</span>
              <button className="secundario" onClick={() => guardar(`/admin/convocatorias/${c.id}`, { ...c, estado: !c.estado }, 'PUT')}>
                {c.estado ? 'Cerrar' : 'Abrir'}
              </button>
            </li>
          ))}
        </ul>
        <form className="barra" onSubmit={async (e) => { e.preventDefault(); if (await guardar('/admin/convocatorias', conv)) setConv({ nombre: '', fechaInicio: '', fechaFin: '' }); }}>
          <input aria-label="Nombre" placeholder="Nombre" required value={conv.nombre} onChange={(e) => setConv({ ...conv, nombre: e.target.value })} />
          <input aria-label="Inicio" type="date" required value={conv.fechaInicio} onChange={(e) => setConv({ ...conv, fechaInicio: e.target.value })} />
          <input aria-label="Fin" type="date" required value={conv.fechaFin} onChange={(e) => setConv({ ...conv, fechaFin: e.target.value })} />
          <button>Crear</button>
        </form>
      </div>
    </section>
  );
}
