'use strict';
(() => {
    const $ = id => document.getElementById(id);
    const estado = new EstadoPreguntas();
    let secBusqueda = 0, secFactores = 0, catalogoOk = false, factoresOk = false, ocupado = false;
    const acciones = {};
    function mensaje(id, texto) { $(id).textContent = texto; $(id).hidden = !texto; }
    function errorCriterios(texto) {
        mensaje('error-criterios', texto);
        for (const id of ['competencia','factor','nombrePregunta']) {
            if (texto) $(id).setAttribute('aria-invalid','true'); else $(id).removeAttribute('aria-invalid');
        }
    }
    async function api(ruta, params = {}) {
        const query = new URLSearchParams(params).toString();
        const res = await fetch(ruta + (query ? '?' + query : ''), {headers:{Accept:'application/json'}, cache:'no-store'});
        if (res.redirected || res.status === 401 || res.status === 403) { window.location.assign('/login'); throw new Error('La sesión finalizó.'); }
        if (!res.headers.get('content-type')?.includes('application/json')) throw new Error('No se pudo consultar la información.');
        const datos = await res.json();
        if (!res.ok) throw new Error(datos.errores?.map(e=>e.mensaje).join(' ') || datos.mensaje || 'No se pudo consultar la información.');
        return datos;
    }
    function opciones(select, filas, inicial) {
        select.replaceChildren(new Option(inicial, ''));
        for (const fila of filas) { const op = new Option(fila.nombre, fila.codigo); op.dataset.nombre = fila.nombre; select.add(op); }
    }
    function habilitar() {
        $('buscar').disabled = ocupado || !catalogoOk || !factoresOk;
        $('nuevo').disabled = ocupado || !acciones.nuevo;
        $('modificar').disabled = ocupado || !acciones.modificar || !estado.seleccion();
        $('eliminar').disabled = ocupado || !acciones.eliminar || !estado.seleccion();
        $('pendientes').hidden = Boolean(acciones.nuevo && acciones.modificar && acciones.eliminar);
    }
    async function cargarFactores() {
        const n = ++secFactores;
        factoresOk = false; $('factor').disabled = true; opciones($('factor'), [], 'Todos los factores'); habilitar();
        try {
            const filas = await api('/api/preguntas/factores', {codigoCompetencia:$('competencia').value});
            if (n !== secFactores) return;
            opciones($('factor'), filas, 'Todos los factores'); factoresOk = true; $('factor').disabled = false;
            mensaje('aviso','');
        } catch(e) { if(n === secFactores) mensaje('aviso', e.message); }
        finally { if(n === secFactores) habilitar(); }
    }
    async function iniciar() {
        try { opciones($('competencia'), await api('/api/preguntas/competencias'), 'Todas las competencias'); catalogoOk = true; await cargarFactores(); }
        catch(e) { mensaje('aviso',e.message); }
        finally { habilitar(); }
    }
    function criterios() {
        return {competencia:$('competencia').selectedOptions[0]?.dataset.nombre || '',factor:$('factor').selectedOptions[0]?.dataset.nombre || '',nombrePregunta:$('nombrePregunta').value.trim()};
    }
    function marcar() {
        for(const tr of $('filas').rows) tr.classList.toggle('elegida', Number(tr.dataset.id) === estado.idSeleccionado);
        const p = estado.seleccion(); $('seleccion').textContent = p ? `Pregunta seleccionada: ${p.nombre} — ${p.enunciado}` : 'Pregunta seleccionada: ninguna.';
        habilitar();
    }
    function render() {
        $('filas').replaceChildren();
        for(const p of estado.filas) {
            const tr = document.createElement('tr'); tr.dataset.id = p.idPregunta;
            const td = tr.insertCell(); const radio = document.createElement('input'); radio.type='radio'; radio.name='seleccionPregunta'; radio.value=p.idPregunta; radio.setAttribute('aria-label',`Seleccionar ${p.nombre}`);
            radio.addEventListener('change',()=>{estado.seleccionar(p.idPregunta);marcar();}); td.append(radio);
            for(const valor of [p.competencia,p.factor,p.enunciado]) tr.insertCell().textContent = valor;
            $('filas').append(tr);
        }
        if (estado.ultimaBusqueda) $('estado').textContent = estado.filas.length ? `Se encontraron ${estado.filas.length} preguntas.` : 'No se encontraron preguntas registradas con los criterios ingresados.';
        else $('estado').textContent = estado.filas.length ? `${estado.filas.length} altas confirmadas.` : 'No se ha realizado ninguna búsqueda.';
        marcar();
    }
    async function buscar(c) {
        if(!Object.values(c).some(v=>v.trim())) { errorCriterios('Debe ingresar al menos un criterio de búsqueda'); $('competencia').focus(); return; }
        errorCriterios(''); mensaje('aviso',''); const n=++secBusqueda; ocupado=true; habilitar();
        try {
            const filas = await api('/api/preguntas', c); if(n !== secBusqueda) return;
            estado.resultado(c,filas); render();
            if(!filas.length && !$('sin-resultados').open) $('sin-resultados').showModal();
        } catch(e) { if(n===secBusqueda) mensaje('aviso',e.message); }
        finally { if(n===secBusqueda) {ocupado=false;habilitar();} }
    }
    $('busqueda').addEventListener('submit',e=>{e.preventDefault();if(!ocupado && catalogoOk && factoresOk) buscar(criterios());});
    $('competencia').addEventListener('change',()=>{errorCriterios('');cargarFactores();});
    $('factor').addEventListener('change',()=>errorCriterios(''));
    $('nombrePregunta').addEventListener('input',e=>{const v=e.target; if(!e.isComposing) {const pos=v.selectionStart;v.value=v.value.toLocaleUpperCase('es-AR').slice(0,100);v.setSelectionRange(pos,pos);}errorCriterios('');});
    $('limpiar').addEventListener('click',()=>{++secBusqueda; ocupado=false;estado.limpiar();$('busqueda').reset();errorCriterios('');mensaje('aviso','');render();cargarFactores();$('competencia').focus();});
    // Los próximos CU registrarán funciones reales. Sin ellos no hay escrituras ni enlaces ficticios.
    async function ejecutar(nombre) {
        if(!acciones[nombre] || ocupado) return;
        const seleccion=estado.seleccion(); if(nombre!=='nuevo'&&!seleccion) return;
        ocupado=true;habilitar();
        try {
            const resultado=await acciones[nombre](seleccion);
            // null = cancelación; conservar la grilla. El resultado se devuelve solo tras COMMIT.
            if(resultado==null) return;
            if(nombre==='eliminar') { estado.quitarSinBusqueda(seleccion.idPregunta); render(); }
            if(estado.ultimaBusqueda) await buscar({...estado.ultimaBusqueda});
            else if(nombre==='nuevo') estado.altasConfirmadas(resultado);
            else if(nombre==='modificar') estado.actualizarSinBusqueda(resultado);
            
            render();
        } catch(e) { mensaje('aviso',e.message); }
        finally { ocupado=false;habilitar(); }
    }
    for(const n of ['nuevo','modificar','eliminar']) $(n).addEventListener('click',()=>ejecutar(n));
    window.gestionPreguntas = Object.freeze({registrarAccion(nombre, fn) {if(!['nuevo','modificar','eliminar'].includes(nombre)||typeof fn!=='function') throw new TypeError('Acción inválida');acciones[nombre]=fn;habilitar();}});
    habilitar(); iniciar();
})();
