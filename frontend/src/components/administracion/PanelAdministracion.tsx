"use client";

import MenuLateral from "./MenuLateral";
import styles from "./panel-administracion.module.css";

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
            <article className={styles.tarjeta}>
              <span>01</span>
              <h3>Candidatos</h3>
              <p>Importación y gestión de candidatos.</p>
            </article>

            <article className={styles.tarjeta}>
              <span>02</span>
              <h3>Puestos</h3>
              <p>Administración de puestos laborales.</p>
            </article>

            <article className={styles.tarjeta}>
              <span>03</span>
              <h3>Preguntas</h3>
              <p>Creación y mantenimiento de preguntas.</p>
            </article>

            <article className={styles.tarjeta}>
              <span>04</span>
              <h3>Opciones de respuesta</h3>
              <p>Administración de opciones de respuesta.</p>
            </article>
          </div>
        </section>
      </main>
    </div>
  );
}
