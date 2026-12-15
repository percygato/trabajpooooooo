import { useEffect, useRef, useState } from 'react';
import { api } from './api.js';
import FichaCarrera from './FichaCarrera.jsx';
import { fichaDe } from './carreras.js';
import estudiante from './img/estudiante.svg';
import logo from './img/logo.png';

const VACIO = { dni: '', programaId: '', colegio: '', celular: '' };
const soloDigitos = (v, max) => v.replace(/\D/g, '').slice(0, max);

export default function Formulario() {
  const [form, setForm] = useState(VACIO);
  const [persona, setPersona] = useState(null);
  const [consulta, setConsulta] = useState({ cargando: false, error: '' });
  const [programas, setProgramas] = useState([]);
  const [convocatoria, setConvocatoria] = useState(null);
  const [aviso, setAviso] = useState('');
  const [exito, setExito] = useState(null);
  const [enviando, setEnviando] = useState(false);
  const [vista, setVista] = useState(null);
  const fichaRef = useRef(null);

  // Al elegir una carrera, la pagina baja hasta su ficha
  useEffect(() => {
    if (vista) fichaRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [vista]);

  const verCarrera = (p) => {
    if (vista?.id === p.id) fichaRef.current?.scrollIntoView({ behavior: 'smooth' });
    else setVista(p);
  };

  const postular = () => {
    setExito(null);
    setForm((f) => ({ ...f, programaId: vista.id }));
    scrollTo({ top: 0, behavior: 'smooth' });
  };

  useEffect(() => {
    api('/public/programas').then(setProgramas).catch((e) => setAviso(e.message));
    api('/public/convocatoria').then(setConvocatoria).catch((e) => setAviso(e.message));
  }, []);

  // Al completar 8 digitos se consulta la identidad automaticamente
  useEffect(() => {
    setPersona(null);
    setConsulta({ cargando: false, error: '' });
    if (form.dni.length !== 8) return;
    const control = new AbortController();
    setConsulta({ cargando: true, error: '' });
    api(`/public/dni/${form.dni}`, { signal: control.signal })
      .then((p) => {
        setPersona(p);
        setConsulta({ cargando: false, error: '' });
      })
      .catch((e) => {
        if (e.name !== 'AbortError') setConsulta({ cargando: false, error: e.message });
      });
    return () => control.abort();
  }, [form.dni]);

  const cambiar = (campo, valor) => {
    setAviso('');
    setForm((f) => ({ ...f, [campo]: valor }));
  };

  async function enviar(e) {
    e.preventDefault();
    if (!persona) return setAviso('Primero ingresa un DNI válido para recuperar tus nombres.');
    if (!/^9\d{8}$/.test(form.celular)) return setAviso('El celular debe tener 9 dígitos y empezar con 9.');
    setEnviando(true);
    setAviso('');
    try {
      const r = await api('/public/inscripciones', { method: 'POST', body: form });
      setExito({ ...r, nombre: `${persona.nombres} ${persona.apellidos}` });
      setForm(VACIO);
    } catch (err) {
      setAviso(err.message);
    } finally {
      setEnviando(false);
    }
  }

  const pasos = [
    ['Tu DNI', Boolean(exito || persona)],
    ['Tus datos', Boolean(exito || form.programaId && form.colegio.length >= 3 && /^9\d{8}$/.test(form.celular))],
    ['Registro', Boolean(exito)],
  ];

  const portada = (
    <aside className="portada">
      <img src={logo} alt="" className="insignia" />
      <img src={estudiante} alt="" className="flota" />
      <h2>Tu futuro empieza aquí</h2>
      <p>Inscríbete en el Centro de Nivelación Académica y prepárate para tu carrera.</p>
      <p className="pista">Toca una carrera para conocerla</p>
      <ul className="carreras">
        {programas.map((p, i) => (
          <li key={p.id} style={{ animationDelay: `${0.3 + i * 0.1}s` }}>
            <button type="button" className={vista?.id === p.id ? 'activa' : ''} onClick={() => verCarrera(p)}>
              <span>{fichaDe(p.nombre).icono} {p.nombre}</span><span aria-hidden="true">↓</span>
            </button>
          </li>
        ))}
      </ul>
    </aside>
  );

  const ficha = vista && <FichaCarrera ref={fichaRef} programa={vista} postular={postular} />;

  const progreso = (
    <ol className="pasos">
      {pasos.map(([nombre, listo], i) => (
        <li key={nombre} className={listo ? 'listo' : ''}><b>{listo ? '✓' : i + 1}</b>{nombre}</li>
      ))}
    </ol>
  );

  if (exito) {
    return (
      <>
      <div className="inscripcion">
      {portada}
      <section className="tarjeta exito" role="status">
        {progreso}
        <div className="confeti" aria-hidden="true">
          {Array.from({ length: 18 }, (_, i) => <i key={i} style={{ left: `${(i * 53) % 100}%`, animationDelay: `${(i % 6) * 0.15}s` }} />)}
        </div>
        <svg className="check" viewBox="0 0 52 52" aria-hidden="true"><circle cx="26" cy="26" r="24" /><path d="M14 27l8 8 16-17" /></svg>
        <h1>Inscripción registrada</h1>
        <p>{exito.nombre}, tus datos se guardaron correctamente.</p>
        <p className="codigo">Código: {exito.codigo}</p>
        <button onClick={() => setExito(null)}>Registrar otro postulante</button>
      </section>
      </div>
      {ficha}
      </>
    );
  }

  return (
    <>
    <div className="inscripcion">
    {portada}
    <form className="tarjeta" onSubmit={enviar}>
      {progreso}
      <h1>Ficha de inscripción</h1>
      {convocatoria && <p className="sub">Convocatoria {convocatoria.nombre}</p>}

      <label>
        🆔 DNI
        <input inputMode="numeric" value={form.dni} required pattern="\d{8}" placeholder="8 dígitos"
          onChange={(e) => cambiar('dni', soloDigitos(e.target.value, 8))} />
      </label>
      {consulta.cargando && <p className="nota"><span className="giro" /> Consultando identidad…</p>}
      {persona && <p className="saludo">👋 ¡Hola, {persona.nombres}!</p>}
      {consulta.error && <p className="error">{consulta.error}</p>}

      <label>
        👤 Nombres
        <input className={persona ? 'lleno' : ''} value={persona?.nombres ?? ''} readOnly placeholder="Se completa con tu DNI" />
      </label>
      <label>
        👥 Apellidos
        <input className={persona ? 'lleno' : ''} value={persona?.apellidos ?? ''} readOnly placeholder="Se completa con tu DNI" />
      </label>
      <label>
        🎓 Programa de estudios
        <select value={form.programaId} required onChange={(e) => cambiar('programaId', e.target.value)}>
          <option value="">Selecciona un programa</option>
          {programas.map((p) => <option key={p.id} value={p.id}>{p.nombre}</option>)}
        </select>
      </label>
      <label>
        🏫 Colegio de procedencia
        <input value={form.colegio} required minLength={3} maxLength={120}
          onChange={(e) => cambiar('colegio', e.target.value)} />
      </label>
      <label>
        📱 Celular (WhatsApp)
        <input inputMode="tel" value={form.celular} required placeholder="9XXXXXXXX"
          onChange={(e) => cambiar('celular', soloDigitos(e.target.value, 9))} />
      </label>

      {aviso && <p className="error" role="alert">{aviso}</p>}
      <button disabled={enviando || !persona || !convocatoria}>
        {enviando ? 'Registrando…' : 'Registrar inscripción'}
      </button>
    </form>
    </div>
    {ficha}
    </>
  );
}
