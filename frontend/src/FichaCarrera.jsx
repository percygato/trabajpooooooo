import { forwardRef } from 'react';
import { fichaDe } from './carreras.js';

const FichaCarrera = forwardRef(function FichaCarrera({ programa, postular }, ref) {
  const d = fichaDe(programa.nombre, programa.descripcion);
  return (
    <section ref={ref} className="ficha" key={programa.id} aria-live="polite">
      <header className="ficha-titulo">
        <span>{d.icono}</span>
        <div>
          <h2>{programa.nombre}</h2>
          <p>{d.resumen}</p>
        </div>
      </header>
      <div className="ficha-grid">
        <article>
          <h3>📅 Cómo se estudia</h3>
          <p>{d.oficial ? '6 semestres académicos' : 'Normalmente 6 semestres académicos'}, combinando teoría, talleres o laboratorios y prácticas en empresas o instituciones.</p>
          <ol className="linea">
            <li><b>Semestres 1 y 2:</b> bases de la carrera</li>
            <li><b>Semestres 3 y 4:</b> especialidad y talleres</li>
            <li><b>Semestres 5 y 6:</b> proyectos y prácticas</li>
          </ol>
        </article>
        {d.aprenderas.length > 0 && (
          <article>
            <h3>📚 Qué aprenderás</h3>
            <ul>{d.aprenderas.map((x) => <li key={x}>{x}</li>)}</ul>
          </article>
        )}
        {d.trabajo.length > 0 && (
          <article>
            <h3>💼 Dónde trabajarás</h3>
            <ul>{d.trabajo.map((x) => <li key={x}>{x}</li>)}</ul>
          </article>
        )}
        {d.ejemplo && (
          <article>
            <h3>💡 {d.ejemplo[0]}</h3>
            <pre>{d.ejemplo[1]}</pre>
          </article>
        )}
      </div>
      <p className="nota">
        {d.oficial ? 'Basado en el prospecto de admisión 2026 del instituto.' : 'Información referencial; confírmala en el instituto.'} El ejemplo es ilustrativo.
      </p>
      <button type="button" onClick={postular}>Quiero postular a esta carrera</button>
    </section>
  );
});

export default FichaCarrera;
