#!/usr/bin/env bash
set -eu
exec node "$(dirname "$0")/north-review.cjs" "$1" "$2"
