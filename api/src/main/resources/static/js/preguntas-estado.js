'use strict';
// Estado separado de la vista: los filtros editados no reemplazan los ya ejecutados.
class EstadoPreguntas {
    constructor() { this.limpiar(); }
    limpiar() { this.ultimaBusqueda = null; this.filas = []; this.idSeleccionado = null; }
    resultado(criterios, filas) {
        this.ultimaBusqueda = Object.freeze({...criterios});
        this.filas = [...filas]; this.idSeleccionado = null;
    }
    seleccionar(id) { this.idSeleccionado = this.filas.some(p => p.idPregunta === id) ? id : null; }
    seleccion() { return this.filas.find(p => p.idPregunta === this.idSeleccionado) || null; }
    altasConfirmadas(filas) {
        const porId = new Map(this.filas.map(p => [p.idPregunta, p]));
        for (const p of filas) porId.set(p.idPregunta, p);
        this.filas = [...porId.values()]; this.idSeleccionado = null;
    }
    actualizarSinBusqueda(p) {
        this.filas = this.filas.map(f => f.idPregunta === p.idPregunta ? p : f);
        this.idSeleccionado = null;
    }
    quitarSinBusqueda(id) {
        this.filas = this.filas.filter(f => f.idPregunta !== id); this.idSeleccionado = null;
    }
}
if (typeof module !== 'undefined') module.exports = EstadoPreguntas;
