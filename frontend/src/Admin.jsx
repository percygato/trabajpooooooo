import { useCallback, useEffect, useState } from 'react';
import { api } from './api.js';
import Catalogos from './Catalogos.jsx';

const leerSesion = () => {
  try {
    return JSON.parse(sessionStorage.getItem('cna-sesion'));
  } catch {
    return null;
  }
};

export default function Admin() {
  const [sesion, setSesion] = useState(leerSesion);

  const salir = () => {
    sessionStorage.removeItem('cna-sesion');
    setSesion(null);
  };

  if (!sesion) {
    return <Login onEntrar={(s) => { sessionStorage.setItem('cna-sesion', JSON.stringify(s)); setSesion(s); }} />;
  }
  return <Panel sesion={sesion} salir={salir} />;
}

function Login({ onEntrar }) {
  const [usuario, setUsuario] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  async function entrar(e) {
    e.preventDefault();
    const auth = btoa(String.fromCharCode(...new TextEncoder().encode(`${usuario}:${password}`)));
    try {
      const yo = await api('/admin/yo', { auth });
      onEntrar({ ...yo, auth });
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <form className="tarjeta login" onSubmit={entrar}>
      <h1>Acceso de administración</h1>
      <label>Usuario<input value={usuario} required autoComplete="username" onChange={(e) => setUsuario(e.target.value)} /></label>
      <label>Contraseña<input type="password" value={password} required autoComplete="current-password" onChange={(e) => setPassword(e.target.value)} /></label>
      {error && <p className="error" role="alert">{error}</p>}
      <button>Ingresar</button>
    </form>
  );
}

function Panel({ sesion, salir }) {
  const { auth, rol } = sesion;
  const [filtro, setFiltro] = useState({ q: '', programaId: '' });
  const [lista, setLista] = useState([]);
  const [programas, setProgramas] = useState([]);
  const [detalle, setDetalle] = useState(null);
  const [error, setError] = useState('');

  const fallo = useCallback((e) => (e.status === 401 ? salir() : setError(e.message)), []);
  const consulta = () => new URLSearchParams(filtro).toString();

  const cargar = useCallback(() => {
    api(`/admin/inscripciones?${new URLSearchParams(filtro)}`, { auth })
      .then((d) => { setLista(d); setError(''); })
      .catch(fallo);
  }, [filtro, auth, fallo]);

  const cargarProgramas = useCallback(() => {
    api('/public/programas').then(setProgramas).catch(fallo);
  }, [fallo]);

  useEffect(() => {
    const t = setTimeout(cargar, 250);
    return () => clearTimeout(t);
  }, [cargar]);
  useEffect(cargarProgramas, [cargarProgramas]);

  async function accion(mensaje, ruta, method) {
    if (!confirm(mensaje)) return;
    try {
      await api(ruta, { auth, method });
      cargar();
    } catch (e) {
      fallo(e);
    }
  }

  async function exportar(formato, extension) {
    try {
      const blob = await api(`/admin/export/${formato}?${consulta()}`, { auth });
      const enlace = document.createElement('a');
      enlace.href = URL.createObjectURL(blob);
      enlace.download = `postulantes.${extension}`;
      enlace.click();
      setTimeout(() => URL.revokeObjectURL(enlace.href), 1000);
    } catch (e) {
      fallo(e);
    }
  }

  return (
    <>
      <section className="tarjeta">
        <div className="barra">
          <h1>Inscripciones ({lista.length})</h1>
          <span>{sesion.usuario} · {rol} <button className="secundario" onClick={salir}>Salir</button></span>
        </div>
        <div className="barra">
          <input aria-label="Buscar" placeholder="Buscar por DNI, nombres o apellidos" value={filtro.q}
            onChange={(e) => setFiltro({ ...filtro, q: e.target.value })} />
          <select aria-label="Filtrar por programa" value={filtro.programaId}
            onChange={(e) => setFiltro({ ...filtro, programaId: e.target.value })}>
            <option value="">Todos los programas</option>
            {programas.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
          </select>
          <button className="secundario" onClick={() => exportar('excel', 'xlsx')}>Excel</button>
          <button className="secundario" onClick={() => exportar('pdf', 'pdf')}>PDF</button>
        </div>
        {error && <p className="error" role="alert">{error}</p>}
        <div className="tabla">
          <table>
            <thead>
              <tr><th>DNI</th><th>Postulante</th><th>Programa</th><th>Celular</th><th>Estado</th><th>Acciones</th></tr>
            </thead>
            <tbody>
              {lista.map((i) => (
                <tr key={i.id} className={i.estado === 'ANULADA' ? 'anulada' : ''}>
                  <td>{i.dni}</td>
                  <td>{i.apellidos}, {i.nombres}</td>
                  <td>{i.programa}</td>
                  <td>{i.celular}</td>
                  <td>{i.estado}</td>
                  <td className="acciones">
                    <button className="secundario" onClick={() => setDetalle(i)}>Ver / editar</button>
                    {i.estado !== 'ANULADA' && (
                      <button className="secundario" onClick={() => accion('¿Anular esta inscripción?', `/admin/inscripciones/${i.id}/anular`, 'PATCH')}>Anular</button>
                    )}
                    {rol === 'ADMIN' && (
                      <button className="peligro" onClick={() => accion('¿Eliminar definitivamente?', `/admin/inscripciones/${i.id}`, 'DELETE')}>Eliminar</button>
                    )}
                  </td>
                </tr>
              ))}
              {lista.length === 0 && <tr><td colSpan="6">No hay inscripciones que coincidan.</td></tr>}
            </tbody>
          </table>
        </div>
      </section>
      {detalle && <Detalle key={detalle.id} inicial={detalle} programas={programas} auth={auth}
        cerrar={() => setDetalle(null)} guardado={() => { setDetalle(null); cargar(); }} />}
      {rol === 'ADMIN' && <Catalogos auth={auth} alCambiar={cargarProgramas} />}
    </>
  );
}

function Detalle({ inicial, programas, auth, cerrar, guardado }) {
  const [f, setF] = useState({ programaId: inicial.programaId, colegio: inicial.colegio, celular: inicial.celular });
  const [error, setError] = useState('');

  async function guardar(e) {
    e.preventDefault();
    try {
      await api(`/admin/inscripciones/${inicial.id}`, { auth, method: 'PUT', body: f });
      guardado();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="fondo">
      <form className="tarjeta" onSubmit={guardar}>
        <h2>{inicial.nombres} {inicial.apellidos}</h2>
        <p className="sub">
          DNI {inicial.dni} · {inicial.convocatoria} · {new Date(inicial.fecha).toLocaleString('es-PE')}
        </p>
        <label>Programa
          <select value={f.programaId} onChange={(e) => setF({ ...f, programaId: e.target.value })}>
            {!programas.some((p) => p.id === inicial.programaId) && <option value={inicial.programaId}>{inicial.programa}</option>}
            {programas.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
          </select>
        </label>
        <label>Colegio<input value={f.colegio} required minLength={3} onChange={(e) => setF({ ...f, colegio: e.target.value })} /></label>
        <label>Celular<input value={f.celular} required pattern="9\d{8}" onChange={(e) => setF({ ...f, celular: e.target.value })} /></label>
        {error && <p className="error">{error}</p>}
        <div className="barra">
          <button>Guardar cambios</button>
          <button type="button" className="secundario" onClick={cerrar}>Cerrar</button>
        </div>
      </form>
    </div>
  );
}
