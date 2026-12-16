#!/bin/sh
set -eu

# No secret in source. Local single-instance demo generates a key on startup
# only if no environment override was provided. Restart invalidates demo tokens.
if [ -z "${JWT_SECRET:-}" ]; then
    JWT_SECRET="$(head -c 48 /dev/urandom | base64 | tr -d '\n')"
    export JWT_SECRET
fi
exec java -jar /app/app.jar
