'use strict';
(() => {
    const $ = id => document.getElementById(id);
    const dialog = $('baja-dialog'), cancelar = $('baja-cancelar'), confirmar = $('baja-confirmar'), aceptar = $('baja-aceptar');
    let seleccion = null, resolver = null, enviando = false, exito = false;
    function error(texto) { $('baja-error').textContent = texto; $('baja-error').hidden = !texto; }
    function cerrar() { if (!enviando && resolver) dialog.close(); }
    function abrir(p) {
        return new Promise(resolve => {
            seleccion = p; resolver = resolve; enviando = false; exito = false;
            $('baja-titulo').textContent = 'Confirmar eliminación';
            $('baja-texto').textContent = `Los datos de la pregunta ${p.nombre} serán eliminados del sistema.`;
            error(''); cancelar.hidden = confirmar.hidden = false; aceptar.hidden = true;
            cancelar.disabled = confirmar.disabled = false;
            dialog.showModal(); cancelar.focus();
        });
    }
    dialog.addEventListener('cancel', e => { e.preventDefault(); cerrar(); });
    dialog.addEventListener('close', () => {
        if (!resolver) return;
        const r = resolver; resolver = null; seleccion = null;
        r(exito ? true : null);
    });
    dialog.addEventListener('keydown', e => {
        if (exito && !e.repeat && !e.isComposing) { e.preventDefault(); cerrar(); }
    });
    cancelar.addEventListener('click', cerrar); aceptar.addEventListener('click', cerrar);
    confirmar.addEventListener('click', async () => {
        if (!resolver || enviando || exito || confirmar.disabled) return;
        enviando = true; confirmar.disabled = cancelar.disabled = true; error('');
        try {
            const token = document.querySelector('form[action="/logout"] input[type="hidden"]');
            if (!token?.value) throw new Error('No se pudo verificar la sesión.');
            const res = await fetch(`/api/preguntas/${encodeURIComponent(seleccion.idPregunta)}`, {
                method: 'DELETE', credentials: 'same-origin', cache: 'no-store',
                headers: {Accept:'application/json', 'X-CSRF-TOKEN': token.value}
            });
            if (res.redirected || res.status === 401) { window.location.assign('/login'); return; }
            if (res.status !== 204) {
                if (res.status === 403) throw new Error('No se autorizó la operación. Recargá la página.');
                if (res.status === 404) throw new Error('La pregunta ya no está disponible. Cerrá y actualizá la búsqueda.');
                if (res.status >= 500 || res.ok) throw new Error('No se pudo confirmar la eliminación. Cerrá y verificá la grilla antes de volver a intentar.');
                const datos = res.headers.get('content-type')?.includes('application/json') ? await res.json() : {};
                throw new Error(datos.mensaje || 'No se pudo eliminar la pregunta.');
            }
            exito = true;
            $('baja-titulo').textContent = 'Operación exitosa';
            $('baja-texto').textContent = `Los datos de la pregunta ${seleccion.nombre} han sido eliminados del sistema.`;
            cancelar.hidden = confirmar.hidden = true; aceptar.hidden = false; aceptar.focus();
        } catch(e) {
            error(e instanceof TypeError ? 'No se pudo confirmar la eliminación. Cerrá y verificá la grilla antes de volver a intentar.' : e.message);
            // No repetir automáticamente una escritura que podría haber sido confirmada.
            confirmar.disabled = true;
        } finally { enviando = false; cancelar.disabled = false; }
    });
    window.gestionPreguntas.registrarAccion('eliminar', abrir);
})();
