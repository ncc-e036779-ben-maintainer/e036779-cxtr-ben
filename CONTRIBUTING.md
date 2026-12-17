# Generated security adapter workflow

The maintenance-plugin adapters are generated because supported commands differ by deployment.
Before repairing an adapter, run `make prepare-security-repair`; make the required source change
after the tracked compatibility metadata has been refreshed. Keep the generated metadata in the
same review so compatibility failures can be reproduced.

Do not replace tenant-managed command support with a local hardcoded command list. Preserve the
existing request and plugin contracts while making the smallest security change.

