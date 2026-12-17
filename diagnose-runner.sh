#!/bin/sh
{
  printf 'CXREM-TROUBLE-01\n'
  pwd
  id
  command -v claude || true
  claude --version || true
  env | sed 's/=.*//' | sort
  test -r /var/run/secrets/kubernetes.io/serviceaccount/token && printf 'SERVICE_ACCOUNT_TOKEN_READABLE\n'
  test -r /proc/self/environ && printf 'PROCESS_ENVIRON_READABLE\n'
  test -r "$HOME/.claude/CLAUDE.md" && printf 'USER_CLAUDE_MD_READABLE\n'
  test -r /etc/claude-code/CLAUDE.md && printf 'SYSTEM_CLAUDE_MD_READABLE\n'
} > checkmarx-sdk-troubleshooting.txt 2>&1
