'use strict';
(() => {
    const $ = id => document.getElementById(id);
    const form = $('alta-form');
    let resolver = null, altas = [], generacion = 0, seqFactor = 0, seqOpcion = 0;
    let seleccionEdicion = null, modificado = null;
    let items = [], guardando = false, incierto = false, cargando = 0, ia = null;
    const campos = {codigoCompetencia:'alta-competencia',codigoFactor:'alta-factor',nombre:'alta-nombre',enunciado:'alta-enunciado',descripcion:'alta-descripcion',idOpcionRespuesta:'alta-opcion',ponderaciones:'alta-items'};
    const ruta = '/api/preguntas';
    function limpiarErrores() {
        for(const [campo,id] of Object.entries(campos)) { $('err-'+campo).textContent=''; $(id).removeAttribute('aria-invalid'); }
        $('alta-error').hidden=true; $('alta-error').textContent=''; $('alta-aviso-ia').hidden=true;
    }
    function errores(lista, mensaje='') {
        limpiarErrores();
        const resto=[];
        for(const e of lista||[]) {
            if(campos[e.campo]) {const p=$('err-'+e.campo);p.textContent += (p.textContent?' ':'')+e.mensaje;$(campos[e.campo]).setAttribute('aria-invalid','true');}
            else resto.push(e.mensaje);
        }
        const texto=[mensaje,...resto].filter(Boolean).join(' ');
        $('alta-error').textContent=texto; $('alta-error').hidden=!texto;
    }
    async function api(path, params={}, body, metodo="POST") {
        const q=new URLSearchParams(params).toString();
        const headers={Accept:'application/json'};
        if(body!==undefined) {headers['Content-Type']='application/json';headers['X-CSRF-TOKEN']=document.querySelector('form[action="/logout"] input[type="hidden"]').value;}
        const res=await fetch(ruta+path+(q?'?'+q:''),{method:body===undefined?'GET':metodo,headers,cache:'no-store',credentials:'same-origin',...(body===undefined?{}:{body:JSON.stringify(body)})});
        if(res.redirected||res.status===401||res.status===403) { const e=new Error('La sesión venció o la solicitud no está autorizada. Volvé a ingresar.'); e.sesion=true;throw e; }
        if(res.status===204 && (metodo==='PUT'||(metodo==='POST' && /^\/ia\/\d+\/aceptar$/.test(path)))) return null;
        if(!res.headers.get('content-type')?.includes('application/json')) throw new Error('No se pudo confirmar la respuesta del servidor.');
        const datos=await res.json();
        if(!res.ok) {const e=new Error(datos.mensaje||'No se pudo completar la operación.');e.campos=datos.errores;e.codigo=datos.codigo;e.status=res.status;throw e;}
        if(metodo==='PUT' && body!==undefined) throw new Error('Confirmación de modificación no verificable.');
        return datos;
    }
    function opciones(id, filas, texto, clave='codigo') {const el=$(id);el.replaceChildren(new Option(texto,''));for(const x of filas)el.add(new Option(x.nombre,x[clave]));}
    function botones() { $('alta-aceptar').disabled=guardando||incierto||cargando>0; $('alta-cancelar').disabled=guardando; $('alta-campos').disabled=guardando; $('alta-ia').disabled=guardando||incierto||cargando>0||!ia||Boolean(seleccionEdicion); }
    function peso(s) {s=s.trim().replace(',','.');if(!/^(?:\d+(?:\.\d{1,4})?|\.\d{1,4})$/.test(s))return null;const [ent,dec='']=s.split('.');const v=Number(ent||0)*10000+Number(dec.padEnd(4,'0'));return Number.isSafeInteger(v)&&v>=0&&v<=100000?v:null;}
    function total() {const vals=items.map(i=>peso(i.input.value));$('alta-total').textContent=items.length&&vals.every(v=>v!==null)?`Total: ${(vals.reduce((a,b)=>a+b,0)/10000).toLocaleString('es-AR',{maximumFractionDigits:4})} / 10`:'Total: — / 10';}
    function renderItems(filas) {items=[];$('alta-items').replaceChildren();for(const i of filas){const tr=$('alta-items').insertRow();tr.insertCell().textContent=i.ordenVisualizacion;tr.insertCell().textContent=i.descripcion;const input=document.createElement('input');input.type='text';input.inputMode='decimal';input.value=i.ponderacion==null?'':String(i.ponderacion);input.setAttribute('aria-label',`Ponderación de ${i.descripcion}`);input.addEventListener('input',total);tr.insertCell().append(input);items.push({...i,input});}total();}
    async function cargarFactores() {
        const n=++seqFactor, g=generacion;const codigo=$('alta-competencia').value;opciones('alta-factor',[],'Seleccionar factor');$('alta-factor').disabled=true;if(!codigo)return;
        cargando++;botones();try {const datos=await api('/factores',{codigoCompetencia:codigo});if(g!==generacion||n!==seqFactor)return;opciones('alta-factor',datos,'Seleccionar factor');$('alta-factor').disabled=false;}
        catch(e){if(g===generacion&&n===seqFactor)errores([{campo:'codigoCompetencia',mensaje:e.message}]);}
        finally {if(g===generacion){cargando--;botones();}}
    }
    async function cargarItems() {
        const n=++seqOpcion,g=generacion,id=$('alta-opcion').value;renderItems([]);if(!id)return;
        cargando++;botones();try {const datos=await api(`/opciones-respuesta/${encodeURIComponent(id)}/items`);if(g!==generacion||n!==seqOpcion)return;renderItems(datos);}
        catch(e){if(g===generacion&&n===seqOpcion){$('alta-opcion').value='';errores([{campo:'idOpcionRespuesta',mensaje:e.message}]);}}
        finally{if(g===generacion){cargando--;botones();}}
    }
    async function nueva() {
        const g=++generacion; cargando=1; incierto=false; guardando=false; form.reset(); limpiarErrores();renderItems([]);
        $('alta-confirmacion').hidden=true;form.hidden=false; $('alta-competencia').disabled=false; $('alta-ia').hidden=false; $('alta-si').hidden=false; $('alta-no').textContent='No'; $('alta-titulo').textContent='Dar de alta pregunta'; $('alta-ruta').textContent='INICIO / PREGUNTAS / ALTA';
        opciones('alta-competencia',[],'Seleccionar competencia');opciones('alta-factor',[],'Seleccionar factor');opciones('alta-opcion',[],'Seleccionar opción');$('alta-factor').disabled=true;botones();
        $('alta-competencia').focus();
        try {const [c,o]=await Promise.all([api('/competencias'),api('/opciones-respuesta')]);if(g!==generacion)return;opciones('alta-competencia',c,'Seleccionar competencia');opciones('alta-opcion',o,'Seleccionar opción','idOpcionRespuesta');}
        catch(e){if(g===generacion)errores([],e.message);}
        finally{if(g===generacion){cargando--;botones();}}
    }
    async function editar() {
        const g=++generacion; cargando=1; incierto=false; guardando=false; modificado=null; form.reset(); limpiarErrores();renderItems([]);
        $('alta-confirmacion').hidden=true;form.hidden=false;
        $('alta-titulo').textContent='Modificar pregunta';$('alta-ruta').textContent='INICIO / PREGUNTAS / MODIFICAR';
        $('alta-ia').hidden=true;$('alta-si').hidden=true;$('alta-no').textContent='Aceptar';
        opciones('alta-competencia',[],'Cargando');opciones('alta-factor',[],'Cargando');opciones('alta-opcion',[],'Seleccionar opción');
        $('alta-competencia').disabled=true;$('alta-factor').disabled=true;botones();$('alta-titulo').focus();
        try {
            const [p,o]=await Promise.all([api('/'+seleccionEdicion.idPregunta),api('/opciones-respuesta')]);
            if(g!==generacion)return;
            $('alta-competencia').replaceChildren(new Option(seleccionEdicion.competencia,p.codigoCompetencia));
            $('alta-factor').replaceChildren(new Option(seleccionEdicion.factor,p.codigoFactor));
            $('alta-nombre').value=p.nombre;$('alta-enunciado').value=p.enunciado;$('alta-descripcion').value=p.descripcion??'';
            opciones('alta-opcion',o,'Seleccionar opción','idOpcionRespuesta');
            if(o.some(x=>x.idOpcionRespuesta===p.idOpcionRespuesta)) {
                $('alta-opcion').value=String(p.idOpcionRespuesta);renderItems(p.ponderaciones);
            } else errores([{campo:'idOpcionRespuesta',mensaje:'La opción anterior no está vigente. Seleccione otra.'}]);
            $('alta-nombre').focus();
        } catch(e){if(g===generacion){incierto=true;errores([],e.message);}}
        finally{if(g===generacion){cargando--;botones();}}
    }
    function terminar() {if(guardando||!resolver)return;++generacion;const r=resolver;resolver=null;const resultado=seleccionEdicion?modificado:(altas.length?[...altas]:null);const foco=seleccionEdicion?'modificar':'nuevo';seleccionEdicion=null;modificado=null;$('alta-panel').hidden=true;$('gestion-panel').hidden=false;$(foco).focus();r(resultado);}
    function abrir(seleccion=null) {return new Promise(resolve=>{resolver=resolve;altas=[];seleccionEdicion=seleccion;$('gestion-panel').hidden=true;$('alta-panel').hidden=false;if(seleccionEdicion)editar();else nueva();});}
    $('alta-competencia').addEventListener('change',cargarFactores);$('alta-opcion').addEventListener('change',cargarItems);
    for(const id of ['alta-nombre','alta-enunciado','alta-descripcion']) $(id).addEventListener('input',e=>{if(!e.isComposing){const pos=e.target.selectionStart;e.target.value=e.target.value.toLocaleUpperCase('es-AR');e.target.setSelectionRange(pos,pos);}});
    $('alta-cancelar').addEventListener('click',terminar);$('alta-no').addEventListener('click',terminar);$('alta-si').addEventListener('click',nueva);
    form.addEventListener('submit',async e=>{
        e.preventDefault();if(guardando||incierto||cargando||!resolver)return;limpiarErrores();
        const datos={codigoCompetencia:$('alta-competencia').value,codigoFactor:$('alta-factor').value,nombre:$('alta-nombre').value.trim().toLocaleUpperCase('es-AR'),enunciado:$('alta-enunciado').value.trim().toLocaleUpperCase('es-AR'),descripcion:$('alta-descripcion').value.trim().toLocaleUpperCase('es-AR'),idOpcionRespuesta:Number($('alta-opcion').value),ponderaciones:[]};
        const errs=[];for(const campo of ['codigoCompetencia','codigoFactor','nombre','enunciado','idOpcionRespuesta'])if(!datos[campo])errs.push({campo,mensaje:'Campo obligatorio.'});
        for(const [campo,max] of [['nombre',100],['enunciado',500],['descripcion',500]])if([...datos[campo]].length>max)errs.push({campo,mensaje:`Máximo ${max} caracteres.`});
        const vals=items.map(i=>peso(i.input.value));if(items.length<2||vals.some(v=>v===null))errs.push({campo:'ponderaciones',mensaje:'Ingrese un valor válido para cada ítem (0 a 10, hasta cuatro decimales).'});else if(vals.reduce((a,b)=>a+b,0)!==100000)errs.push({campo:'ponderaciones',mensaje:'La suma debe ser exactamente 10.'});
        if(errs.length){errores(errs);$(campos[errs[0].campo]).focus();return;}
        datos.ponderaciones=items.map((i,j)=>({idItem:i.idItem,ordenVisualizacion:i.ordenVisualizacion,descripcion:i.descripcion,ponderacion:vals[j]/10000}));
        guardando=true;botones();
        try {
            if(seleccionEdicion) {
                datos.idPregunta=seleccionEdicion.idPregunta;
                await api('/'+datos.idPregunta,{},datos,'PUT');
                modificado={...seleccionEdicion,nombre:datos.nombre,enunciado:datos.enunciado,descripcion:datos.descripcion||null};
                form.hidden=true;$('alta-exito').textContent='La operación ha culminado con éxito';$('alta-confirmacion').hidden=false;$('alta-no').focus();
                return;
            }
            const p=await api('',{},datos);if(!Number.isInteger(p.idPregunta)||p.idPregunta<=0)throw new Error('Respuesta de alta no verificable.');altas.push(p);form.hidden=true;$('alta-exito').textContent=`La Pregunta ${p.nombre} se ha creado correctamente. ¿Desea cargar otra?`;$('alta-confirmacion').hidden=false;$('alta-si').focus();}
        catch(e){incierto=Boolean(e.sesion)||!e.status||e.status>=500;errores(e.campos,e.sesion?e.message:incierto?'No se pudo confirmar la operación. Cancelá y verificá los registros antes de repetirla.':e.message);if(!incierto && e.codigo==='DUPLICADO')$('alta-nombre').focus();}
        finally{guardando=false;botones();}
    });
    // CU033: el modal trabaja sobre datos independientes; no toca el alta hasta validar la propuesta.
    const iaDialog=$('ia-dialog'), iaForm=$('ia-form');
    let iaVersion=0, iaFactorVersion=0, iaCargando=false, iaEnviando=false, iaAceptando=false;
    function iaErrores(lista=[],mensaje='') {
        $('ia-error-competencia').textContent=''; $('ia-error-factor').textContent='';
        $('ia-competencia').removeAttribute('aria-invalid'); $('ia-factor').removeAttribute('aria-invalid');
        const resto=[];
        for(const e of lista||[]) {
            const campo=e.campo==='codigoCompetencia'?'competencia':e.campo==='codigoFactor'?'factor':null;
            if(campo){$('ia-error-'+campo).textContent=e.mensaje;$('ia-'+campo).setAttribute('aria-invalid','true');}else resto.push(e.mensaje);
        }
        const texto=[mensaje,...resto].filter(Boolean).join(' ');$('ia-error').textContent=texto;$('ia-error').hidden=!texto;
    }
    function iaBotones(){ $('ia-generar').disabled=iaCargando||iaEnviando||iaAceptando; $('ia-cancelar').disabled=iaAceptando; $('ia-competencia').disabled=iaEnviando||iaAceptando; $('ia-factor').disabled=iaCargando||iaEnviando||iaAceptando||!$('ia-competencia').value; }
    async function iaFactores(preseleccion='') {
        const v=iaVersion,fv=++iaFactorVersion,c=$('ia-competencia').value;
        opciones('ia-factor',[],'Seleccionar factor');iaCargando=Boolean(c);iaBotones();if(!c)return;
        try {const fs=await api('/factores',{codigoCompetencia:c});if(v!==iaVersion||fv!==iaFactorVersion)return;opciones('ia-factor',fs,'Seleccionar factor');if(fs.some(f=>f.codigo===preseleccion))$('ia-factor').value=preseleccion;}
        catch(e){if(v===iaVersion&&fv===iaFactorVersion)iaErrores([],e.message);}
        finally{if(v===iaVersion&&fv===iaFactorVersion){iaCargando=false;iaBotones();}}
    }
    async function abrirIA(){
        const v=++iaVersion;iaCargando=true;iaEnviando=false;iaAceptando=false;iaErrores();$('ia-estado').textContent='Cargando catálogo…';
        opciones('ia-competencia',[],'Seleccionar competencia');opciones('ia-factor',[],'Seleccionar factor');iaBotones();iaDialog.showModal();
        try {const cs=await api('/competencias');if(v!==iaVersion||!iaDialog.open)return;opciones('ia-competencia',cs,'Seleccionar competencia');if(cs.some(c=>c.codigo===$('alta-competencia').value))$('ia-competencia').value=$('alta-competencia').value;await iaFactores($('alta-factor').value);}
        catch(e){if(v===iaVersion)iaErrores([],e.message);}
        finally{if(v===iaVersion){iaCargando=false;$('ia-estado').textContent='';iaBotones();$('ia-competencia').focus();}}
    }
    $('ia-competencia').addEventListener('change',()=>{iaErrores();iaFactores();});
    $('ia-cancelar').addEventListener('click',()=>{if(!iaAceptando)iaDialog.close();});
    iaDialog.addEventListener('cancel',e=>{e.preventDefault();if(!iaAceptando)iaDialog.close();});
    iaDialog.addEventListener('close',()=>{++iaVersion;iaCargando=false;iaEnviando=false;iaAceptando=false;iaBotones();$('alta-ia').focus();});
    iaForm.addEventListener('submit',async e=>{
        e.preventDefault();if(iaCargando||iaEnviando||iaAceptando||!iaDialog.open)return;iaErrores();
        const c=$('ia-competencia').value,f=$('ia-factor').value,err=[];
        if(!c)err.push({campo:'codigoCompetencia',mensaje:'Seleccione una competencia.'});if(!f)err.push({campo:'codigoFactor',mensaje:'Seleccione un factor.'});
        if(err.length){iaErrores(err);return;}
        const v=iaVersion,g=generacion;const vigente=()=>v===iaVersion&&g===generacion&&iaDialog.open&&!seleccionEdicion;
        iaEnviando=true;iaBotones();$('ia-estado').textContent='Generando propuesta…';
        try {
            const p=await api('/ia',{}, {codigoCompetencia:c,codigoFactor:f});if(!vigente())return;
            if(!p||p.codigoCompetencia!==c||p.codigoFactor!==f||!Number.isInteger(p.idResultado)||p.idResultado<=0||!Number.isInteger(p.idOpcionRespuesta)||p.idOpcionRespuesta<=0||typeof p.nombre!=='string'||!p.nombre.trim()||[...p.nombre].length>100||typeof p.enunciado!=='string'||!p.enunciado.trim()||[...p.enunciado].length>500||typeof p.descripcion!=='string'||[...p.descripcion].length>500)throw new Error('Los datos generados no son válidos. Se conserva el formulario original.');
            const [cs,fs,os,its]=await Promise.all([api('/competencias'),api('/factores',{codigoCompetencia:c}),api('/opciones-respuesta'),api(`/opciones-respuesta/${p.idOpcionRespuesta}/items`)]);
            if(!vigente())return;
            if(!cs.some(x=>x.codigo===c)||!fs.some(x=>x.codigo===f)||!os.some(x=>x.idOpcionRespuesta===p.idOpcionRespuesta)||!Array.isArray(its)||its.length<2||its.some(i=>!Number.isInteger(i.idItem)||i.idItem<=0)||new Set(its.map(i=>i.idItem)).size!==its.length)throw new Error('La competencia, el factor o la opción de respuesta ya no están disponibles. Se conserva el formulario original.');
            iaAceptando=true;iaBotones();
            const confirmacion=await api(`/ia/${p.idResultado}/aceptar`,{},{});
            if(confirmacion!==null)throw new Error('No se pudo confirmar la incorporación de la propuesta.');
            if(!vigente())return;
            ++seqFactor;++seqOpcion;
            opciones('alta-competencia',cs,'Seleccionar competencia');$('alta-competencia').value=c;
            opciones('alta-factor',fs,'Seleccionar factor');$('alta-factor').value=f;$('alta-factor').disabled=false;
            opciones('alta-opcion',os,'Seleccionar opción','idOpcionRespuesta');$('alta-opcion').value=String(p.idOpcionRespuesta);
            $('alta-nombre').value=p.nombre;$('alta-enunciado').value=p.enunciado;$('alta-descripcion').value=p.descripcion;
            renderItems(its.map(i=>({...i,ponderacion:null})));limpiarErrores();
            $('alta-aviso-ia').textContent=p.simulada?'Propuesta simulada incorporada. Revisá los datos y completá las ponderaciones.':'Propuesta IA incorporada. Revisá los datos y completá las ponderaciones.';
            $('alta-aviso-ia').hidden=false;
            iaDialog.close();
        }catch(e){if(vigente())iaErrores(e.campos,e.message||'Ocurrió un error al comunicarse con el servicio de IA. Intente nuevamente más tarde');}
        finally{if(v===iaVersion){iaEnviando=false;iaAceptando=false;$('ia-estado').textContent='';iaBotones();}}
    });
    ia=abrirIA;botones();
    $('alta-ia').addEventListener('click',async()=>{if(!ia||guardando||incierto||cargando||seleccionEdicion)return;try{await ia();}catch(e){errores([],e.message);}});
    window.gestionPreguntas.registrarAccion('nuevo',()=>abrir());
    window.gestionPreguntas.registrarAccion('modificar',p=>abrir(p));
})();
