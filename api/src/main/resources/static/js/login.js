'use strict';
const tipos=document.getElementById('tipos'), formulario=document.getElementById('login'), candidato=document.getElementById('loginCandidato');
const usuario=document.getElementById('usuario'), clave=document.getElementById('contrasenia');
const tipoDoc=document.getElementById('tipoDocumento'), documento=document.getElementById('nroDocumento');
const mensaje=document.getElementById('mensaje'), aviso=document.getElementById('aviso');
if(mensaje.textContent.trim()) aviso.hidden=false;
function mostrar(form){tipos.hidden=true;formulario.hidden=form!==formulario;candidato.hidden=form!==candidato;}
function foco(){if(!formulario.hidden)usuario.focus();else if(!candidato.hidden)tipoDoc.focus();else document.getElementById('consultor').focus();}
function limpiarAviso(){aviso.hidden=true;mensaje.textContent='';mensaje.classList.remove('error');}
document.getElementById('aceptarAviso').addEventListener('click',()=>{limpiarAviso();foco();});
function volver(){formulario.reset();candidato.reset();limpiarAviso();formulario.hidden=true;candidato.hidden=true;tipos.hidden=false;foco();}
document.getElementById('consultor').addEventListener('click',()=>{limpiarAviso();mostrar(formulario);foco();});
document.getElementById('candidato').addEventListener('click',()=>{limpiarAviso();mostrar(candidato);foco();});
document.getElementById('salir').addEventListener('click',volver);
document.getElementById('salirCandidato').addEventListener('click',volver);
usuario.addEventListener('input',()=>{usuario.value=usuario.value.toUpperCase().slice(0,15);});
formulario.addEventListener('submit',()=>{usuario.value=usuario.value.trim().toUpperCase().slice(0,15);});
candidato.addEventListener('submit',()=>{documento.value=documento.value.trim();});
const params=new URLSearchParams(location.search);
if(params.has('error')||params.has('servicio')){mensaje.classList.add('error');formulario.reset();mostrar(formulario);document.getElementById('aceptarAviso').focus();}
else if(params.has('errorCandidato')||params.has('servicioCandidato')){mensaje.classList.add('error');candidato.reset();mostrar(candidato);document.getElementById('aceptarAviso').focus();}
