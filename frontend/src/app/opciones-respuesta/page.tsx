"use client";
import { MarcoModulo } from "@/components/evaluaciones/MarcoModulo";
import AdministracionClient from "@/components/administracion/AdministracionClient";

export default function Page() {
  return (
    <MarcoModulo
      rolRequerido="CONSULTOR"
      etiquetaCu="ADMIN"
      titulo="Panel de administración"
    >
      {() => <AdministracionClient seccion="opciones-respuesta" />}
    </MarcoModulo>
  );
}
