// Fichas informativas. "oficial: true" = basado en el prospecto de admision 2026 del instituto
// (institutocajas.edu.pe). Las demas son referenciales. Los ejemplos practicos son ilustrativos.
const f = (claves, oficial, icono, resumen, aprenderas, trabajo, ejemplo) =>
  ({ claves, oficial, icono, resumen, aprenderas, trabajo, ejemplo });

const FICHAS = [
  f(['programacion web', 'diseno y prog'], true, '🌐', 'Crea sitios web, aplicaciones móviles y bases de datos.',
    ['Programación web y móvil', 'Bases de datos e integración', 'Seguridad web', 'Marketing digital y comercio electrónico'],
    ['Entidades financieras', 'Gobiernos regionales y municipios', 'Empresas públicas y privadas'],
    ['Tu primera página web', '<h1>Hola, CNA</h1>\n<button onclick="alert(\'¡Inscrito!\')">Inscribirme</button>']),
  f(['comput', 'informat'], false, '💻', 'Aprende a programar, dar soporte y administrar la información de una organización.',
    ['Lógica de programación', 'Páginas y aplicaciones web', 'Bases de datos', 'Redes y soporte de equipos'],
    ['Áreas de sistemas', 'Soporte técnico', 'Desarrollo de software'],
    ['Un programa que decide si apruebas', 'const nota = 15;\nif (nota >= 13) console.log("Aprobado");\nelse console.log("A reforzar");']),
  f(['administracion', 'empresas'], false, '📊', 'Aprende a planificar, organizar y dirigir un negocio.',
    ['Gestión de personas', 'Marketing y ventas', 'Finanzas básicas', 'Planes de negocio'],
    ['Empresas comerciales y de servicios', 'Entidades públicas', 'Tu propio emprendimiento'],
    ['¿Cuánto debo vender para no perder?', 'Gastos fijos al mes:   S/ 1200\nGanancia por producto: S/ 4\nPunto de equilibrio:   1200 / 4 = 300 productos']),
  f(['asistencia admin'], true, '🗂️', 'Apoya la gestión de una empresa con ofimática y técnicas secretariales.',
    ['Gestión documentaria', 'Recursos humanos y finanzas', 'Eventos y protocolo'],
    ['Empresas públicas y privadas', 'Municipalidades y ministerios', 'Empresas de marketing'],
    ['Ordenar la correspondencia', 'Recibir → Registrar → Derivar → Hacer seguimiento → Archivar']),
  f(['enfer'], false, '🩺', 'Aprende a cuidar a las personas y apoyar al equipo de salud.',
    ['Anatomía y primeros auxilios', 'Signos vitales', 'Bioseguridad', 'Salud comunitaria'],
    ['Hospitales y centros de salud', 'Clínicas', 'Postas y campañas de salud'],
    ['En la práctica de laboratorio', '1. Lavado de manos\n2. Presentarse al paciente\n3. Medir temperatura, pulso y presión\n4. Registrar y avisar cualquier alerta']),
  f(['contab'], false, '🧮', 'Aprende a registrar y analizar el dinero de una empresa.',
    ['Contabilidad general', 'Tributación y comprobantes', 'Planillas', 'Estados financieros'],
    ['Estudios contables', 'Áreas de finanzas', 'Negocios y entidades públicas'],
    ['Una venta al contado de S/ 118', 'Entra a caja:        S/ 118\n  Venta:             S/ 100\n  IGV (18 %):        S/  18']),
  f(['automotriz'], true, '🔧', 'Diagnostica, mantiene y repara vehículos modernos.',
    ['Mantenimiento preventivo', 'Sistemas eléctricos y electrónicos', 'Transmisión', 'Gestión del motor'],
    ['Talleres automotrices', 'Centros mineros'],
    ['El auto no enciende: ¿qué revisas?', '1. Carga de la batería\n2. Bornes y fusibles\n3. Motor de arranque\n4. Escáner para leer códigos de falla']),
  f(['maquinaria'], true, '🚜', 'Repara y mantiene la maquinaria pesada.',
    ['Mecánica de banco y soldadura', 'Motores de combustión', 'Sistemas hidráulicos y de frenos', 'Electricidad y mantenimiento productivo'],
    ['Talleres', 'Maestranzas municipales', 'Centros mineros'],
    ['Antes de encender un cargador frontal', 'Revisar aceite, refrigerante, mangueras hidráulicas, llantas y frenos']),
  f(['electricidad'], true, '⚡', 'Instala y mantiene líneas, tableros, máquinas y sistemas automáticos.',
    ['Instalaciones eléctricas', 'Alimentación de edificios y máquinas', 'Automatización y control'],
    ['Empresas eléctricas', 'Industrias y minería', 'Empresas de servicios'],
    ['Ley de Ohm en el taller', 'Voltaje = 220 V, resistencia = 44 Ω\nCorriente = 220 / 44 = 5 A']),
  f(['electronica'], true, '🔌', 'Instala, programa y mantiene sistemas electrónicos.',
    ['Circuitos digitales', 'Sistemas embebidos', 'Automatización y redes industriales', 'Desarrollo de proyectos'],
    ['Minería e industria', 'Telecomunicaciones', 'Sistemas de seguridad'],
    ['Encender un LED con Arduino', 'digitalWrite(13, HIGH);\ndelay(1000);\ndigitalWrite(13, LOW);']),
  f(['produccion'], true, '⚙️', 'Planifica la producción industrial y controla su calidad.',
    ['Tecnología de soldadura', 'Mecanizado y matricería', 'Manufactura y automatización'],
    ['Plantas metalmecánicas', 'Operación de máquinas', 'Diseño de procesos de manufactura'],
    ['Fabricar un eje en el torno', 'Leer el plano → medir → tornear → verificar con vernier']),
  f(['metalurg'], true, '⛏️', 'Procesa minerales para obtener metales refinados.',
    ['Muestreo y reducción de minerales', 'Concentración y procesos metalúrgicos', 'Refinación y fundición'],
    ['Plantas concentradoras', 'Fundiciones', 'Laboratorios metalúrgicos'],
    ['Ley de un mineral', '2 kg de cobre en 100 kg de mineral = ley de 2 % Cu']),
  f(['quimic'], true, '🧪', 'Realiza análisis físico-químicos y control de calidad.',
    ['Muestreo y análisis', 'Análisis de procesos industriales', 'Métodos instrumentales'],
    ['Minería y laboratorios', 'Plantas de tratamiento de agua', 'Industria de alimentos, cemento, plásticos y fármacos'],
    ['¿El agua es ácida o básica?', 'pH < 7 ácida · pH = 7 neutra · pH > 7 básica']),
];

const limpiar = (s) => s.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();

export function fichaDe(nombre, descripcion) {
  const n = limpiar(nombre);
  return FICHAS.find((x) => x.claves.some((c) => n.includes(c)))
    ?? f([], false, '📘', descripcion || 'Pronto publicaremos más información.', [], [], null);
}
