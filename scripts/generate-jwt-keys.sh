#!/usr/bin/env bash
# Generates a fresh RSA key pair for signing/verifying JWTs.
# The private key is written outside of version control (.keys/ is gitignored).
#
# Usage: scripts/generate-jwt-keys.sh [output-dir]   (default: .keys)
set -euo pipefail

OUT_DIR="${1:-.keys}"
mkdir -p "$OUT_DIR"
chmod 700 "$OUT_DIR"

if [[ -e "$OUT_DIR/privateKey.pem" ]]; then
  echo "Refusing to overwrite existing $OUT_DIR/privateKey.pem" >&2
  exit 1
fi

# PKCS#8 private key (what smallrye-jwt expects) + matching public key
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out "$OUT_DIR/privateKey.pem"
openssl rsa -pubout -in "$OUT_DIR/privateKey.pem" -out "$OUT_DIR/publicKey.pem"
chmod 600 "$OUT_DIR/privateKey.pem"

cat <<EOF

Keys written to $OUT_DIR. Point the application at them:

  export JWT_SIGN_KEY_LOCATION=file:$(cd "$OUT_DIR" && pwd)/privateKey.pem
  export JWT_VERIFY_KEY_LOCATION=file:$(cd "$OUT_DIR" && pwd)/publicKey.pem

In stage/prod mount the private key as a secret and set the same variables.
EOF
