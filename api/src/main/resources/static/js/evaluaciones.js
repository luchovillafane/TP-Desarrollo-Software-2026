'use strict';
(()=>{
const $=id=>document.getElementById(id), seleccion=new Map();let encontrados=[],id=null,ocupado=false,detalle=null,confirmado=false,incierto=false;
const header=document.querySelector('meta[name=csrf-header]').content,token=document.querySelector('meta[name=csrf-token]').content;
function mensaje(s='',err=true){$('mensaje').textContent=s;$('mensaje').classList.toggle('error',err);}
async function pedir(path,body,archivo=false){const h={Accept:archivo?'application/vnd.ms-excel':'application/json'};let options={headers:h,cache:'no-store'};if(body!==undefined){h['Content-Type']='application/json';h[header]=token;options.method='POST';options.body=JSON.stringify(body);}const res=await fetch('/api/evaluaciones/'+path,options);if(res.redirected||res.status===401||res.status===403){if(!confirmado)location.assign('/login');throw Error('La sesión venció o no está autorizada. Volvé a iniciar sesión.');}if(!res.ok){let dato;try{dato=await res.json();}catch{}throw Error(dato?.errores?.map(e=>e.mensaje).join('\n')||dato?.mensaje||'No se pudo completar la operación.');}return archivo?res:res.json();}
async function ejecutar(fn){if(ocupado)return;ocupado=true;const controles=[...document.querySelectorAll('button,input,select')].filter(x=>!x.disabled);controles.forEach(x=>x.disabled=true);mensaje();try{await fn();}catch(e){mensaje(e.message||'Error de comunicación.');}finally{controles.forEach(x=>x.disabled=false);ocupado=false;}} 
function paso(n){for(let i=1;i<=3;i++)$('paso'+i).hidden=i!==n;$('progreso').textContent='Paso '+n+' de 3 · '+['','Selección de candidatos','Selección del puesto','Candidatos y claves'][n];}
function celda(tr,v){const td=tr.insertCell();td.textContent=v??'';return td;}
function dibujar(tbody,filas,check=true){tbody.replaceChildren();for(const c of filas){const tr=tbody.insertRow();if(check){const cb=document.createElement('input');cb.type='checkbox';cb.value=c.nroCandidato;cb.setAttribute('aria-label','Seleccionar '+c.apellido+' '+c.nombre);celda(tr,'').append(cb);}for(const v of [c.nroCandidato,c.apellido,c.nombre])celda(tr,v);}}
function lista(){dibujar($('elegidos'),[...seleccion.values()]);$('seleccionados').textContent=seleccion.size+' candidatos seleccionados.';}
function marcados(id){return [...$(id).querySelectorAll('input:checked')].map(x=>x.value);}
function seleccionRequest(){return {candidatos:[...seleccion.keys()],codigoPuesto:$('puesto').value};}
for(const k of ['apellido','nombre','nro'])$(k).addEventListener('input',()=>{$(k).value=$(k).value.toUpperCase();});
$('filtros').addEventListener('submit',e=>{e.preventDefault();ejecutar(async()=>{encontrados=await pedir('candidatos?'+new URLSearchParams({apellido:$('apellido').value,nombre:$('nombre').value,nroCandidato:$('nro').value}));dibujar($('encontrados'),encontrados);$('conteo').textContent=encontrados.length+' candidatos encontrados.';});});
$('filtros').addEventListener('reset',()=>{encontrados=[];dibujar($('encontrados'),[]);$('conteo').textContent='';mensaje();});
$('agregar').addEventListener('click',()=>{const ns=marcados('encontrados');if(!ns.length){mensaje('Debe seleccionar uno o más candidatos.');return;}for(const c of encontrados)if(ns.includes(c.nroCandidato))seleccion.set(c.nroCandidato,c);lista();mensaje();});
$('quitar').addEventListener('click',()=>{for(const n of marcados('elegidos'))seleccion.delete(n);lista();mensaje();});
$('siguiente1').addEventListener('click',()=>ejecutar(async()=>{if(!seleccion.size)throw Error('Debe seleccionar uno o más candidatos.');const no=await pedir('disponibilidad',seleccionRequest());if(no.length)throw Error('Poseen cuestionario activo o en proceso:\n'+no.map(c=>c.apellido+', '+c.nombre+' ('+c.nroCandidato+')').join('\n'));const ps=await pedir('puestos');$('puesto').replaceChildren(new Option('Seleccione una función',''));for(const p of ps)$('puesto').add(new Option(p.nombre+' · '+p.empresa,p.codigo));detalle=null;$('competencias').replaceChildren();paso(2);}));
$('volver1').addEventListener('click',()=>{mensaje();paso(1);});
$('puesto').addEventListener('change',()=>ejecutar(async()=>{detalle=null;$('competencias').replaceChildren();if(!$('puesto').value)return;const d=await pedir('puesto?'+new URLSearchParams({codigo:$('puesto').value}));detalle=d;for(const c of d.requisitos){const tr=$('competencias').insertRow();for(const v of [c.codigoCompetencia,c.nombreCompetencia,c.puntajeMinimo])celda(tr,v);}if(d.competenciasNoEvaluables.length){$('listaNoEvaluable').textContent=d.competenciasNoEvaluables.join('; ');$('noEvaluable').showModal();}}));
$('noEvaluable').addEventListener('cancel',e=>e.preventDefault());$('aceptarNoEvaluable').addEventListener('click',()=>location.assign('/inicio'));
$('siguiente2').addEventListener('click',()=>ejecutar(async()=>{if(!detalle||detalle.codigoPuesto!==$('puesto').value)throw Error('Seleccione una función.');if(detalle.competenciasNoEvaluables.length)throw Error('El puesto no es evaluable.');const b=await pedir('preparar',seleccionRequest());id=b.id;$('puestoElegido').textContent=b.puesto;$('minimosConfirmacion').textContent='Competencias y mínimos: '+b.requisitos.map(c=>c.nombre+' ('+c.puntaje+')').join('; ');$('claves').replaceChildren();for(const c of b.candidatos){const tr=$('claves').insertRow();for(const v of [c.apellido,c.nombre,c.tipoDocumento,c.nroDocumento,c.claveAcceso])celda(tr,v);}paso(3);}));
$('finalizar').addEventListener('click',()=>ejecutar(async()=>{if(!id||incierto||confirmado)return;if(!window.confirm('¿Confirma la evaluación de los candidatos seleccionados?'))return;try{const r=await pedir('confirmar',{id});confirmado=true;$('guardada').textContent='Evaluación guardada correctamente (#'+r.idProcesoEvaluacion+').';$('acciones-confirmar').hidden=true;$('acciones-exportar').hidden=false;mensaje('Evaluación confirmada.',false);}catch(e){incierto=true;throw Error(e.message+'\nVerifique el estado antes de iniciar otra evaluación. No repita la confirmación.');}}));
async function salir(){if(id)await pedir('descartar',{id});$('claves').replaceChildren();location.assign('/inicio');}
for(const b of document.querySelectorAll('.cancelar'))b.addEventListener('click',()=>ejecutar(async()=>{if(window.confirm('¿Salir de esta evaluación?'))await salir();}));
$('terminar').addEventListener('click',()=>ejecutar(salir));
$('exportar').addEventListener('click',()=>ejecutar(async()=>{
    const r=await pedir('exportar',{id},true);
    const cd=r.headers.get('Content-Disposition')||'';
    const m=cd.match(/filename\*=UTF-8''([^;]+)/i);
    const nombre=m?decodeURIComponent(m[1]):'Candidatos.xls';
    const blob=await r.blob();
    let destino=null;
    // El selector nativo requiere contexto seguro y activacion del usuario.
    if(typeof window.showSaveFilePicker==='function' && navigator.userActivation?.isActive!==false){
        try{
            destino=await window.showSaveFilePicker({suggestedName:nombre,types:[{description:'Excel 97-2003',accept:{'application/vnd.ms-excel':['.xls']}}]});
        }catch(e){
            if(e.name==='AbortError'){mensaje('Guardado cancelado. Puede intentar nuevamente o salir.',false);return;}
            if(e.name!=='SecurityError'&&e.name!=='NotAllowedError')throw e;
        }
    }
    if(destino){
        const escritura=await destino.createWritable();
        try{await escritura.write(blob);await escritura.close();}
        catch(e){try{await escritura.abort();}catch{}throw e;}
        try{await salir();}
        catch(e){$('terminar').textContent='Volver al men\u00fa';mensaje('Archivo guardado. No se pudo retornar al men\u00fa: '+e.message);}
        return;
    }
    // Descarga convencional: el navegador no comunica si se cancela el guardado.
    const url=URL.createObjectURL(blob);const a=document.createElement('a');
    a.href=url;a.download=nombre;document.body.append(a);a.click();a.remove();
    setTimeout(()=>URL.revokeObjectURL(url),60000);
    $('terminar').textContent='Volver al men\u00fa';
    mensaje('Archivo generado. Verifique que se haya guardado antes de volver al men\u00fa. Si cancel\u00f3, puede exportar nuevamente.',false);
}));
lista();
})();
