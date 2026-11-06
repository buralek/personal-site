#!/usr/bin/env bash
# Which pods in the release namespace aren't Ready, and why. `helm --wait` only
# says it timed out; this says a container's waiting reason (CrashLoopBackOff,
# ErrImagePull, …), the reason its last run ended (OOMKilled, Error, …), and the
# recent warnings.
#
# Run by `make local-why` against the local cluster, and by the deploy workflow
# when a prod deploy fails. Read-only.
#
# Usage: infra/scripts/why.sh <kube-context> [namespace]
set -euo pipefail

context=${1:?usage: why.sh <kube-context> [namespace]}
namespace=${2:-personal-site}
# Named on every call, so a shell pointed at another cluster is never asked.
kubectl=(kubectl --context "$context" -n "$namespace")

echo "Pods not Ready (pod phase; container: current state / how its last run ended):"
"${kubectl[@]}" get pods -o jsonpath='{range .items[?(@.status.phase!="Succeeded")]}{.metadata.name} {.status.phase}{range .status.containerStatuses[?(@.ready==false)]}{"\n    "}{.name}: {.state.waiting.reason}{.state.terminated.reason} / {.lastState.terminated.reason} (restarts: {.restartCount}){end}{"\n"}{end}' \
  | awk '/^[^ ]/ { pod = $0; if ($2 != "Running") { print "  " pod; pod = "" } next } { if (pod) { print "  " pod; pod = "" } print }'

echo "Recent warnings:"
"${kubectl[@]}" get events --field-selector type=Warning --sort-by=.lastTimestamp \
  -o custom-columns='OBJECT:.involvedObject.name,REASON:.reason,MESSAGE:.message' | tail -n 10
