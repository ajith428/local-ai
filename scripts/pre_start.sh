
#!/usr/bin/env bash

set -Eeuo pipefail

# --------------------------------------------------
# Project configuration
# --------------------------------------------------

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$PROJECT_ROOT"

COMPOSE_FILE="$PROJECT_ROOT/compose.yaml"
POSTGRES_SERVICE="postgres"

POSTGRES_USER="gar_local_ai_user"
POSTGRES_DB="gar_local_ai_db"

OLLAMA_HOST="http://127.0.0.1:11434"
export OLLAMA_HOST="$OLLAMA_HOST"

MODELS=(
    "qwen3.5:9b"
    "qwen2.5-coder:7b"
    "gemma4:e4b-it-qat"
)

POSTGRES_TIMEOUT=120
OLLAMA_TIMEOUT=120

mkdir -p "$PROJECT_ROOT/.local"

echo "=========================================="
echo " Preparing Local AI Environment"
echo "=========================================="

# --------------------------------------------------
# 1. Check required commands
# --------------------------------------------------

for cmd in podman curl ollama; do
    if ! command -v "$cmd" >/dev/null 2>&1; then
        echo "ERROR: Required command '$cmd' not found."
        exit 1
    fi
done

# --------------------------------------------------
# 2. Start Podman machine if necessary
# --------------------------------------------------

echo "Checking Podman machine..."

if ! podman info >/dev/null 2>&1; then
    echo "Podman is not available. Starting Podman machine..."

    if ! podman machine start; then
        echo "Podman machine could not be started."
        exit 1
    fi
fi

# Verify Podman is available
if ! podman info >/dev/null 2>&1; then
    echo "ERROR: Podman is still unavailable."
    exit 1
fi

echo "Podman is ready."

# --------------------------------------------------
# 3. Verify Compose provider
# --------------------------------------------------

if command -v podman-compose >/dev/null 2>&1; then
    COMPOSE=(podman-compose)
elif podman compose version >/dev/null 2>&1; then
    COMPOSE=(podman compose)
else
    echo "ERROR: Podman Compose provider unavailable."
    echo "Install using: brew install podman-compose"
    exit 1
fi

echo "Compose provider is ready."

# --------------------------------------------------
# 3. Start PostgreSQL
# --------------------------------------------------

echo ""
echo "[2/4] Starting PostgreSQL..."

"${COMPOSE[@]}" -f "$COMPOSE_FILE" up -d "$POSTGRES_SERVICE"

echo "Waiting for PostgreSQL..."

POSTGRES_READY=false
ELAPSED=0

while [[ "$ELAPSED" -lt "$POSTGRES_TIMEOUT" ]]; do

    CONTAINER_ID=$(
        "${COMPOSE[@]}" -f "$COMPOSE_FILE" ps -q "$POSTGRES_SERVICE"
    )

    if [[ -n "$CONTAINER_ID" ]] &&
       podman exec "$CONTAINER_ID" \
           pg_isready -U "$POSTGRES_USER" -d "$POSTGRES_DB" \
           >/dev/null 2>&1; then

        POSTGRES_READY=true
        break
    fi

    sleep 2
    ELAPSED=$((ELAPSED + 2))
done

if [[ "$POSTGRES_READY" != true ]]; then
    echo "ERROR: PostgreSQL did not become ready."

    "${COMPOSE[@]}" -f "$COMPOSE_FILE" \
        logs --tail=50 "$POSTGRES_SERVICE"

    exit 1
fi

echo "PostgreSQL is ready."

# --------------------------------------------------
# 4. Start Ollama
# --------------------------------------------------

echo ""
echo "[3/4] Checking Ollama..."

if ! curl -fsS "$OLLAMA_HOST/api/tags" >/dev/null 2>&1; then

    echo "Starting Ollama server..."

    nohup ollama serve \
        > "$PROJECT_ROOT/.local/ollama.log" \
        2>&1 </dev/null &

    echo "Ollama PID: $!"
fi

echo "Waiting for Ollama..."

OLLAMA_READY=false
ELAPSED=0

while [[ "$ELAPSED" -lt "$OLLAMA_TIMEOUT" ]]; do

    if curl -fsS "$OLLAMA_HOST/api/tags" >/dev/null 2>&1; then
        OLLAMA_READY=true
        break
    fi

    sleep 2
    ELAPSED=$((ELAPSED + 2))
done

if [[ "$OLLAMA_READY" != true ]]; then
    echo "ERROR: Ollama did not become ready."
    echo "Check .local/ollama.log"
    exit 1
fi

echo "Ollama is ready."

# --------------------------------------------------
# 5. Pull missing models
# --------------------------------------------------

echo ""
echo "[4/4] Checking Ollama models..."

INSTALLED_MODELS="$(ollama list)"

for model in "${MODELS[@]}"; do

    if echo "$INSTALLED_MODELS" |
        awk 'NR > 1 {print $1}' |
        grep -Fxq "$model"; then

        echo "Already installed: $model"

    else

        echo "Pulling model: $model"
        ollama pull "$model"

        # Refresh installed model list after pull
        INSTALLED_MODELS="$(ollama list)"
    fi

done

echo ""
echo "=========================================="
echo " Local AI Environment Ready"
echo "=========================================="
