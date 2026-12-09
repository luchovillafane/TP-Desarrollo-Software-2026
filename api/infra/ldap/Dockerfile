FROM debian:trixie-slim
RUN apt-get update && echo 'slapd slapd/no_configuration boolean true' | debconf-set-selections && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends slapd ldap-utils openssl ca-certificates && rm -rf /var/lib/apt/lists/*
COPY entrypoint.sh /usr/local/bin/tp-ldap
RUN chmod 0755 /usr/local/bin/tp-ldap
EXPOSE 636
ENTRYPOINT ["/usr/local/bin/tp-ldap"]
