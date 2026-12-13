"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import styles from "./menu-lateral.module.css";

const opcionesMenu = [
  { nombre: "Inicio", ruta: "/", icono: "⌂" },
  { nombre: "Candidatos", ruta: "/candidatos", icono: "♙" },
  { nombre: "Puestos", ruta: "/puestos", icono: "▣" },
  { nombre: "Preguntas", ruta: "/preguntas", icono: "?" },
  {
    nombre: "Opciones de respuesta",
    ruta: "/opciones-respuesta",
    icono: "☷",
  },
  { nombre: "Evaluaciones", ruta: "/evaluaciones", icono: "✓" },
  { nombre: "Orden de mérito", ruta: "/orden-merito", icono: "★" },
];

export default function MenuLateral() {
  const rutaActual = usePathname();
  return (
    <aside className={styles.menu}>
      <div className={styles.logo}>
        <span className={styles.logoNumero}>27</span>
        <div>
          <h2>Gestión de Evaluaciones</h2>
          <p>Grupo 27 · UTN FRSF</p>
        </div>
      </div>

      <nav className={styles.navegacion} aria-label="Menú principal">
        <p className={styles.etiqueta}>MENÚ PRINCIPAL</p>

        {opcionesMenu.map((opcion) => (
          <Link key={opcion.ruta} href={opcion.ruta} className={styles.enlace} aria-current={rutaActual === opcion.ruta ? "page" : undefined}>
            <span className={styles.icono}>{opcion.icono}</span>
            <span>{opcion.nombre}</span>
          </Link>
        ))}
      </nav>

      <div className={styles.pie}>
        Sistema de gestión
        <br />
        Universidad Tecnológica Nacional
      </div>
    </aside>
  );
}
