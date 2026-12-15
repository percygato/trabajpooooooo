import { useEffect, useState } from 'react';
import Formulario from './Formulario.jsx';
import Admin from './Admin.jsx';
import logo from './img/logo.png';

export default function App() {
  const [ruta, setRuta] = useState(location.hash);

  useEffect(() => {
    const cambiar = () => setRuta(location.hash);
    addEventListener('hashchange', cambiar);
    return () => removeEventListener('hashchange', cambiar);
  }, []);

  const esAdmin = ruta === '#/admin';
  return (
    <>
      <header>
        <img src={logo} alt="Logo del IESTP Andrés Avelino Cáceres Dorregaray" className="logo" />
        <div>
          <strong>IESTP «Andrés Avelino Cáceres Dorregaray»</strong>
          <span>Centro de Nivelación Académica (CNA)</span>
        </div>
        <a href={esAdmin ? '#/' : '#/admin'}>{esAdmin ? 'Ir a inscripción' : 'Administración'}</a>
      </header>
      <main className={esAdmin ? 'ancho' : 'portal'}>{esAdmin ? <Admin /> : <Formulario />}</main>
    </>
  );
}
