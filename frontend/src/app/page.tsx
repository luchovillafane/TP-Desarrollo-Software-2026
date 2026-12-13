"use client";

import { MarcoModulo } from "@/components/evaluaciones/MarcoModulo";
import PanelAdministracion from "@/components/administracion/PanelAdministracion";

export default function Home() {
  return (
    <MarcoModulo
      rolRequerido="CONSULTOR"
      etiquetaCu="CU001"
      titulo="Panel de administración"
    >
      {() => <PanelAdministracion />}
    </MarcoModulo>
  );
}
