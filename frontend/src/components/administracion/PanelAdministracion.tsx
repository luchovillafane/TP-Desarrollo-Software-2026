"use client";

import Link from "next/link";
import MenuLateral from "./MenuLateral";
import styles from "./panel-administracion.module.css";

const accesos = [
  { numero: "01", nombre: "Candidatos", descripcion: "Importación y gestión de candidatos.", ruta: "/candidatos" },
  { numero: "02", nombre: "Puestos", descripcion: "Alta de puestos y competencias requeridas.", ruta: "/puestos" },
  { numero: "03", nombre: "Preguntas", descripcion: "Búsqueda, alta, modificación y baja de preguntas.", ruta: "/preguntas" },
  { numero: "04", nombre: "Opciones de respuesta", descripcion: "Consulta y creación de opciones e ítems.", ruta: "/opciones-respuesta" },
];

export default function PanelAdministracion() {
  return (
    <div className={styles.contenedor}>
      <MenuLateral />
      <main className={styles.contenido}>
        <header className={styles.encabezado}>
          <div>
            <p className={styles.subtitulo}>PANEL DE ADMINISTRACIÓN</p>
            <h1>Bienvenido al sistema</h1>
            <p>Gestión de Evaluaciones de Perfiles</p>
          </div>
        </header>
        <section className={styles.seccion}>
          <h2>Accesos rápidos</h2>
          <p>Seleccioná una funcionalidad para comenzar a trabajar.</p>
          <div className={styles.tarjetas}>
            {accesos.map((acceso) => (
              <Link href={acceso.ruta} key={acceso.ruta} className={styles.tarjeta}>
                <span>{acceso.numero}</span>
                <h3>{acceso.nombre}</h3>
                <p>{acceso.descripcion}</p>
                <strong>Ingresar →</strong>
              </Link>
            ))}
          </div>
        </section>
      </main>
    </div>
  );
}
