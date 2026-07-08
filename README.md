# connector-generator

Base template repository for creating new Hevo connectors. This repo serves as the foundation for generating new connector repositories through the automated repo creation process.

## Creating a New Connector

### 1. Request New Connector Repository

Follow the [New Repo Creation Guide](https://hevodata.atlassian.net/wiki/spaces/DEVX/pages/3299475488/New+repo+creation+at+Hevo):

1. Raise a PR in the `hevo-repo-generator` repository
2. Once the PR is merged, a new connector repository will be automatically generated
3. Clone your newly created connector repository

### 2. Setup Development Environment

```bash
# Clone the generated connector repo
git clone git@github.com:hevoio/your-connector-name.git
cd your-connector-name

# Install hevo-connector-agent and activate venv
./setup-python-env.sh
source .venv/bin/activate
```

### 3. Initialize Connector

```bash
# For model-driven path — copies commands + collects API doc inputs
hca initialize --model-driven

# For interactive path — full setup with Snowflake, research agents, etc.
hca initialize
```

`--model-driven` prompts for: connector name, API doc URL, FireCrawl key (optional). Saves to `generated/init.json` so `/generate-json` runs without prompting inside Claude. Use `--with-erd` to also prompt for an ERD link.

### 4. Build Your Connector

Two paths to build a connector. Pick the one that fits your situation, or mix both.

#### Interactive Path — step by step, manual control

Best for: debugging, adding individual objects, learning the framework.

```bash
/implement-test-connection        # Build authentication
/validate-test-connection         # Test connection
/add-poll-task orders             # Implement data extraction for an object
/validate-poll-task orders        # Test CDC behavior with real API
/enable-auth-tests                # Enable TCK auth tests
/enable-data-tests                # Enable TCK schema/data tests
```

#### Model-Driven Path — generate from API docs

Best for: new connectors from scratch, fastest path to a working connector.

```bash
/generate-json                    # Crawl API docs, generate JSON model (prompts interactively)
# Review generated/model.json and fix if needed
/generate-connector generated/model.json    # Generate complete Java connector
/validate-generated-connector               # Validate all objects against real API
/validate-poll-task orders                  # Or validate one object at a time
```

#### Both paths work together

Generate a connector with the model-driven path, then use interactive commands to refine:

```bash
/generate-json                              # Generate model from API docs
/generate-connector generated/model.json    # Generate connector
/add-poll-task new_object                   # Add an object interactively
/validate-poll-task orders                  # Debug a specific object
```

#### Adding new objects later

```bash
/generate-connector generated/model.json --only new_object
```

Only generates the new PollTask. Existing files (with manual bug fixes) are untouched.

### All Commands

#### Interactive (Claude Code)

| Command | Description |
|---------|-------------|
| `/implement-test-connection` | Build authentication layer |
| `/validate-test-connection` | Test and debug connection |
| `/add-poll-task` | Implement data extraction for an object |
| `/validate-poll-task` | Test CDC behavior with real API |
| `/remove-poll-task` | Safely remove a PollTask |
| `/enable-auth-tests` | Enable TCK authentication tests |
| `/enable-data-tests` | Enable TCK schema/data tests |

#### Model-Driven (Generator)

| Command | Description |
|---------|-------------|
| `/generate-json <url> [extra_urls...]` | Generate JSON model from API docs |
| `/generate-json --add <url or name>` | Add a single object to existing model |
| `/generate-json --update <url or name>` | Re-research and replace an existing object |
| `/generate-connector <model.json>` | Generate complete connector from model |
| `/generate-connector <model.json> --only obj1,obj2` | Generate only specific objects (backs up existing) |
| `/validate-generated-connector` | Validate all objects against real API |

#### CLI (`hca`)

| Command | Description |
|---------|-------------|
| `hca initialize` | Interactive path — full setup with Snowflake, research config |
| `hca initialize --model-driven` | Model-driven path — copy commands + collect API doc inputs only |
| `hca plan` | Run full workflow (init → research → test connection) |
| `hca scope-research` | Analyze connector scope from API docs |

## Architecture

This repo provides **Java infrastructure only**. All Python/AI tooling comes from `hevo-connector-agent` via `hca initialize` or `/generate-connector`:

```
┌─────────────────────────────────────────────────────────────────┐
│                 connector-generator (this repo)                 │
├─────────────────────────────────────────────────────────────────┤
│  src/main/java/          Java connector infrastructure          │
│  setup-python-env.sh     Installs hevo-connector-agent          │
│  build.gradle.kts        Gradle build configuration             │
│  Dockerfile              Container configuration                │
└─────────────────────────────────────────────────────────────────┘
                              +
┌─────────────────────────────────────────────────────────────────┐
│              hevo-connector-agent (installed via setup script)   │
├─────────────────────────────────────────────────────────────────┤
│  .claude/                Claude Code commands & skills           │
│  CLAUDE.md               AI guidance                            │
│  hooks/                  Code validation hooks                  │
└─────────────────────────────────────────────────────────────────┘
```

## After Setup

Your connector will have:

```
your-connector/
├── .claude/                    # Claude Code commands
│   ├── commands/               # /add-poll-task, /generate-json, etc.
│   ├── skills/                 # CDK and SaaS-CDK patterns
│   └── settings.json           # Hooks configuration
├── CLAUDE.md                   # AI guidance
├── hooks/                      # Code validation hooks
├── generated/                  # Created during development
│   ├── init.json               # Connector configuration
│   ├── model.json              # JSON model (model-driven path)
│   └── test_config.json        # Test credentials (gitignored)
├── src/main/java/              # Java implementation
├── setup-python-env.sh
└── build.gradle.kts
```

## Runtime Config (optional)

Connectors can declare runtime tuning knobs an operator can override per integration — the
connector-owned runtime config feature (H2-77864). Knobs live in
`src/main/resources/connectors/<connector_id>/runtime_config.yaml` under a `spec:` block; CI bundles
the file into `combined_metadata.yaml` and hermes registers it.

**The file is optional and most connectors omit it.** The CF TCK (`RuntimeConfigTests`) skips when
it is absent. Add a knob only when the connector reads it at runtime
(`MapUtils.getInteger(integrationConfig, "<key>")`).

In the model-driven path, list knobs under the model's `runtime_config` array and
`hca generate-connector` emits the YAML for you (see the
[runtime config section of the model-driven guide](https://github.com/hevoio/hevo-connector-agent/blob/dev/docs/model-driven-connector-generation-guide.md)).
Otherwise hand-author the file. Five framework-owned keys
(`max_fetch_data_threads`, `ingestor_threads`, the task-completion timeouts) come from
`CfRuntimeConfigSpec` with sensible defaults — only restate one (with `scope: framework`) to ship a
different default.

> Requires `connectorFrameworkVersion` ≥ `1.24.0` (set in `gradle.properties`), which ships
> `RuntimeConfigLoader` and the TCK.

## Build Commands

```bash
./gradlew build           # Build the project
./gradlew test            # Run tests
./gradlew compileJava     # Compile only
./gradlew shadowJar       # Create executable JAR
./gradlew spotlessApply   # Format code
```

## Updating hevo-connector-agent

```bash
# Install a specific version
HCA_VERSION=1.0.9 ./setup-python-env.sh

# Force reinstall current version
./setup-python-env.sh --force

# Use local development copy
./setup-python-env.sh --local /path/to/hevo-connector-agent
```

## Git Hooks Setup

```bash
sh bin/add-git-precommit-hook.sh
```

## Documentation
- [Connector Development Guide](https://github.com/hevoio/hevo-connector-agent/blob/dev/docs/connector-development-guide.md)
- [hevo-connector-agent Documentation](https://github.com/hevoio/hevo-connector-agent/blob/dev/docs/hevo-connector-agent.md)
