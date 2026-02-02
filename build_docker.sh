#!/bin/bash
NAMESPACE="${1:-codebase_b100_app}"
docker build -t "$NAMESPACE" .