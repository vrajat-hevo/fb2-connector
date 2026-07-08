#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
HCA_VERSION="${HCA_VERSION:-1.0.9}"
USE_LOCAL="false"
LOCAL_PATH=""
FORCE_UPDATE="false"

# Parse arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        --local)
            USE_LOCAL="true"
            if [[ -n "${2:-}" && ! "$2" =~ ^-- ]]; then
                LOCAL_PATH="$2"
                shift
            fi
            ;;
        --force|-f)
            FORCE_UPDATE="true"
            ;;
        --help|-h)
            echo "Usage: $0 [--local <path>] [--force|-f]"
            echo ""
            echo "Options:"
            echo "  --local <path>  Use local hevo-connector-agent for development"
            echo "                  <path> is the path to the hevo-connector-agent directory"
            echo "  --force, -f     Force reinstall hevo-connector-agent"
            echo "  --help, -h      Show this help message"
            echo ""
            echo "Environment Variables:"
            echo "  HCA_VERSION    Version to install from GitHub (default: 1.0.9)"
            echo ""
            echo "Examples:"
            echo "  $0                                      # Install from GitHub"
            echo "  $0 --local /path/to/hevo-connector-agent  # Use local for development"
            echo "  $0 --force                              # Force reinstall from GitHub"
            echo "  HCA_VERSION=1.0.9 $0                    # Install specific version"
            exit 0
            ;;
        *)
            echo "Unknown option: $1"
            echo "Run '$0 --help' for more information."
            exit 1
            ;;
    esac
    shift
done

# Determine source
if [ "$USE_LOCAL" = "true" ]; then
    if [ -z "$LOCAL_PATH" ]; then
        echo "Error: --local requires a path argument"
        echo "Usage: $0 --local <path-to-hevo-connector-agent>"
        exit 1
    fi
    # Resolve to absolute path
    HCA_PATH="$(cd "$LOCAL_PATH" 2>/dev/null && pwd || echo "$LOCAL_PATH")"
    if [ ! -d "$HCA_PATH" ] || [ ! -f "$HCA_PATH/pyproject.toml" ]; then
        echo "Error: hevo-connector-agent not found at $LOCAL_PATH"
        exit 1
    fi
    echo "Using local hevo-connector-agent (editable install) from $HCA_PATH"
else
    HCA_DEPENDENCY="hevo-connector-agent @ git+ssh://git@github.com/hevoio/hevo-connector-agent.git@v${HCA_VERSION}"
    echo "Installing hevo-connector-agent v${HCA_VERSION} from GitHub"
fi

echo "Setting up Python environment..."

# Check/install uv
if ! command -v uv &> /dev/null; then
    echo "Installing uv package manager..."
    curl -LsSf https://astral.sh/uv/install.sh | sh
    export PATH="$HOME/.cargo/bin:$PATH"
fi

# Create pyproject.toml
if [ "$USE_LOCAL" = "true" ]; then
    cat > "${SCRIPT_DIR}/pyproject.toml" << EOF
[project]
name = "connector"
version = "1.0.0"
requires-python = ">=3.11"
dependencies = ["hevo-connector-agent"]

[tool.uv.sources]
hevo-connector-agent = { path = "${HCA_PATH}", editable = true }
EOF
else
    cat > "${SCRIPT_DIR}/pyproject.toml" << EOF
[project]
name = "connector"
version = "1.0.0"
requires-python = ">=3.11"
dependencies = ["${HCA_DEPENDENCY}"]
EOF
fi

# Create .python-version
echo "3.12" > "${SCRIPT_DIR}/.python-version"

# Install dependencies
if [ "$USE_LOCAL" = "true" ]; then
    # Always reinstall to ensure editable link is fresh
    uv sync --reinstall-package hevo-connector-agent

    # Remove force-included files that shadow the editable source.
    # Hatchling copies force-include files even in editable installs, and these
    # copies in site-packages take precedence over the .pth-based source path.
    SITE_PKGS="$(${SCRIPT_DIR}/.venv/bin/python -c 'import sysconfig; print(sysconfig.get_paths()["purelib"])')"
    rm -f "${SITE_PKGS}/cli.py" "${SITE_PKGS}/CLAUDE.md"
    rm -rf "${SITE_PKGS}/.claude"
elif [ "$FORCE_UPDATE" = "true" ]; then
    uv sync --reinstall-package hevo-connector-agent
else
    uv sync
fi

echo ""
echo "✅ Setup complete!"
echo ""
echo "Next steps:"
echo "  Interactive Path"
echo "  source .venv/bin/activate"
echo "  hca initialize                        # interactive path (full setup)"
echo "    /implement-test-connection"
echo "    /validate-test-connection"
echo "    /add-poll-task orders"
echo "    /validate-poll-task orders"
echo ""
echo "   Model-driven Path"
echo "  source .venv/bin/activate"
echo "  hca initialize --model-driven"
echo "    /generate-json"
echo "    # Review generated/model.json and fix if needed"
echo "    /generate-connector generated/model.json"
echo "    /validate-generated-connector"
echo ""
echo "  CLI:"
echo "    hca plan                            # Run full workflow"
echo "    hca scope-research                  # Analyze connector scope from API docs"
