#!/usr/bin/env bash
# Gera o JAR e um ZIP pronto para enviar aos testadores (pasta + LEIA-ME).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

mvn clean package -DskipTests
VERSION="$(mvn help:evaluate -Dexpression=project.version -q -DforceStdout)"
ARTIFACT="dfcodelab-${VERSION}.jar"
JAR_PATH="${ROOT}/target/${ARTIFACT}"

# Garantir que desafios (resources) entraram no uber JAR — builds pela IDE as vezes geram JAR so com .class
JSON_IN_JAR="$(jar tf "$JAR_PATH" | grep -c '^challenges/.*\.json$' || true)"
if [ "$JSON_IN_JAR" -lt 150 ]; then
  echo "ERRO: O JAR nao contem os JSON de desafios (encontrados: ${JSON_IN_JAR}; esperado ~160)." >&2
  echo "Gere sempre com: mvn clean package -DskipTests na raiz do projeto (nao use so 'Build JAR' da IDE)." >&2
  exit 1
fi

STAGE="${ROOT}/dist/dfcodelab-${VERSION}"

rm -rf "$STAGE" "${ROOT}/dist/dfcodelab-${VERSION}.zip"
mkdir -p "$STAGE"
cp "$JAR_PATH" "$STAGE/"

cat > "$STAGE/LEIA-ME.txt" << EOF
================================================================================
  DFCODELAB — versao ${VERSION} (teste com usuarios)
================================================================================

O que e
  Ambiente de aprendizado de logica de programacao (interface de terminal).

Requisito
  Java 21 ou superior (JDK ou JRE).
  Download sugerido: https://adoptium.net/temurin/releases/?version=21

Como executar
  1. Extrair esta pasta (ou colocar o arquivo .jar onde quiser).
  2. No terminal, na pasta do JAR:
       java -jar ${ARTIFACT}
  (Ou dar duplo clique no .jar, se o sistema associar ao Java.)

Primeiro teste
  - Abrir um exemplo, rodar (F5), usar o assistente (F1) e desafios (F2).
  Relatar problemas: descreva SO, versao do Java e o que aconteceu.

Developed by DFCODELAB
================================================================================
EOF

(
  cd "${ROOT}/dist"
  zip -r "dfcodelab-${VERSION}.zip" "dfcodelab-${VERSION}"
)

echo ""
echo "Pronto."
echo "  JAR:    $JAR_PATH  (${JSON_IN_JAR} desafios .json embutidos)"
echo "  Pasta:  ${STAGE}"
echo "  ZIP:    ${ROOT}/dist/dfcodelab-${VERSION}.zip"
echo ""
echo "Envie o arquivo ZIP (ou so o JAR + LEIA-ME) aos testadores."
