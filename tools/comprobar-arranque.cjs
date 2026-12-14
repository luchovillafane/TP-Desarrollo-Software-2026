// Solo verifica disponibilidad; no inicia sesion ni imprime credenciales.
const https = require('node:https');
const fs = require('node:fs');
const [modo, certificado] = process.argv.slice(2);
if (!['backend', 'frontend'].includes(modo)) process.exit(1);
const backend = modo === 'backend';
const url = backend ? 'https://127.0.0.1:8443/verificar' : 'https://localhost:3000/backend/api/auth/csrf';
const opciones = backend ? {ca: fs.readFileSync(certificado)} : {};
const req = https.get(url, opciones, res => {
    let body = '';
    res.setEncoding('utf8');
    res.on('data', s => { body += s; if (body.length > 65536) req.destroy(); });
    res.on('end', () => {
        try {
            const data = JSON.parse(body);
            const correcto = res.statusCode === 200 && (backend
                ? ['postgresql','flyway','ldaps','https'].every(k => data[k] === true)
                : typeof data.token === 'string' && !!data.token && typeof data.headerName === 'string');
            process.exitCode = correcto ? 0 : 1;
        } catch { process.exitCode = 1; }
    });
});
req.setTimeout(8000, () => req.destroy(new Error('Timeout')));
req.on('error', () => { process.exitCode = 1; });
