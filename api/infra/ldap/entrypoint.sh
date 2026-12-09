#!/bin/sh
set -eu
base=/var/lib/ldap-tp
mkdir -p "$base/db" "$base/tls"
chmod 700 "$base/db" "$base/tls"
if [ ! -s "$base/tls/ca.crt" ]; then
  umask 077
  openssl req -x509 -newkey rsa:3072 -nodes -days 1825 -sha256 \
    -subj '/CN=Grupo27 LDAP Dev CA' -addext 'basicConstraints=critical,CA:TRUE' \
    -addext 'keyUsage=critical,keyCertSign,cRLSign' \
    -keyout "$base/tls/ca.key" -out "$base/tls/ca.crt"
  openssl req -new -newkey rsa:2048 -nodes -subj '/CN=localhost' \
    -keyout "$base/tls/server.key" -out /tmp/ldap.csr
  printf '%s\n' 'subjectAltName=DNS:localhost,DNS:ldap,IP:127.0.0.1' 'extendedKeyUsage=serverAuth' 'basicConstraints=CA:FALSE' > /tmp/ldap.ext
  openssl x509 -req -in /tmp/ldap.csr -CA "$base/tls/ca.crt" -CAkey "$base/tls/ca.key" -CAcreateserial -days 825 -sha256 -extfile /tmp/ldap.ext -out "$base/tls/server.crt"
  rm -f /tmp/ldap.csr /tmp/ldap.ext
  chmod 644 "$base/tls/ca.crt" "$base/tls/server.crt"
fi
adminhash=$(slappasswd -s "$LDAP_ADMIN_PASSWORD")
cat > /tmp/tp-slapd.conf <<CONF
include /etc/ldap/schema/core.schema
include /etc/ldap/schema/cosine.schema
include /etc/ldap/schema/inetorgperson.schema
pidfile /tmp/tp-slapd.pid
argsfile /tmp/tp-slapd.args
modulepath /usr/lib/ldap
moduleload back_mdb
TLSCertificateFile $base/tls/server.crt
TLSCertificateKeyFile $base/tls/server.key
TLSCACertificateFile $base/tls/ca.crt
TLSVerifyClient never
database mdb
maxsize 1073741824
suffix "dc=grupo27,dc=local"
rootdn "cn=admin,dc=grupo27,dc=local"
rootpw $adminhash
directory $base/db
index objectClass eq
access to attrs=userPassword by self write by anonymous auth by * none
access to * by users read by * none
CONF
if [ ! -f "$base/db/data.mdb" ]; then
  userhash=$(slappasswd -s "$LDAP_TEST_PASSWORD")
  cat > /tmp/tp-initial.ldif <<LDIF
dn: dc=grupo27,dc=local
objectClass: top
objectClass: dcObject
objectClass: organization
dc: grupo27
o: Grupo 27

dn: ou=people,dc=grupo27,dc=local
objectClass: organizationalUnit
ou: people

dn: uid=consultor,ou=people,dc=grupo27,dc=local
objectClass: inetOrgPerson
uid: consultor
cn: Consultor de prueba
sn: Prueba
userPassword: $userhash
LDIF
  slapadd -f /tmp/tp-slapd.conf -l /tmp/tp-initial.ldif
  rm -f /tmp/tp-initial.ldif
fi
chown -R openldap:openldap "$base/db" "$base/tls"
chown openldap:openldap /tmp/tp-slapd.conf
chmod 600 /tmp/tp-slapd.conf
exec slapd -f /tmp/tp-slapd.conf -h 'ldaps://0.0.0.0:636/' -u openldap -g openldap -d 0
