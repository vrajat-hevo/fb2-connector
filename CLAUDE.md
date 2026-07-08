# Connector Development (Pre-Initialization)

This connector has not been initialized yet. Run the following to set up:

```bash
./setup-python-env.sh           # Install hevo-connector-agent
source .venv/bin/activate       # Activate virtual environment
hca initialize                        # Initialize connector + copy Claude Code config
```

After `hca initialize`, this file will be replaced with comprehensive AI guidance including:
- Project overview and architecture
- Development commands
- Implementation patterns and best practices
- Testing philosophy
- Schema management

## Quick Reference

```bash
# Setup
./setup-python-env.sh
source .venv/bin/activate
hca initialize                        # interactive path (full setup)
hca initialize --model-driven         # model-driven path (API doc inputs only)

# Development workflow
hca plan
hca scope-research

# Interactive path (available after hca initialize)
/implement-test-connection
/validate-test-connection
/add-poll-task
/validate-poll-task

# Model-driven path (available after hca initialize --model-driven)
/generate-json
/generate-connector generated/model.json
/validate-generated-connector
```

## Documentation

- [Connector Development Guide](https://github.com/hevoio/hevo-connector-agent/blob/dev/docs/connector-development-guide.md)
- [hevo-connector-agent Documentation](https://github.com/hevoio/hevo-connector-agent/blob/dev/docs/hevo-connector-agent.md)
