#!/usr/bin/env bash
cd "$(dirname "$0")/.." || exit 1
[ -f logs/pids ] && while read p; do pkill -P "$p" 2>/dev/null; kill "$p" 2>/dev/null; done < logs/pids
echo "Services arretes."
