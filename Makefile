# Local stack on Rancher Desktop's k3s. Thin wrappers: make prints every
# docker/helm/kubectl command before running it, so each can be run by hand.
# See infra/README.md.

CHART          := infra/helm/personal-site
RELEASE        := personal-site
NAMESPACE      := personal-site
# Every helm/kubectl call names this context explicitly, so a shell pointed at
# another cluster can never receive this stack.
KUBE_CONTEXT   := rancher-desktop
BACKEND_IMAGE  := localhost/personal-site/backend:local
FRONTEND_IMAGE := localhost/personal-site/frontend:local
SECRETS        := $(CHART)/values-local.secrets.yaml
# How long `local-up` waits for every pod to be Ready. Enough to pull the
# observability images on a first install; a crash-looping pod never becomes
# Ready, and helm keeps waiting until this runs out.
UP_TIMEOUT     := 5m
# 7 GiB allocatable: what an 8 GB Rancher Desktop VM leaves after the OS.
MIN_NODE_MEMORY_KI := 7340032

HELM    := helm --kube-context $(KUBE_CONTEXT)
KUBECTL := kubectl --context $(KUBE_CONTEXT)
VALUES  := -f $(CHART)/values-local.yaml -f $(SECRETS)
# The image IDs are resolved by the shell when the recipe runs. A rebuilt image
# keeps its tag, so the changed ID is what makes Helm roll its pod.
IMAGE_IDS = --set backend.image.id=$$(docker image inspect -f '{{.Id}}' $(BACKEND_IMAGE)) \
            --set frontend.image.id=$$(docker image inspect -f '{{.Id}}' $(FRONTEND_IMAGE))

.DEFAULT_GOAL := help
.PHONY: help local-check local-images local-deps local-up local-template \
        local-lint local-test local-status local-why local-stop local-start \
        local-down

help: ## List the targets
	@grep -E '^[a-z-]+:.*## ' $(MAKEFILE_LIST) | awk -F ':.*## ' '{ printf "  %-16s %s\n", $$1, $$2 }'

local-check: ## Check docker, the cluster and helm are reachable
	@docker info >/dev/null 2>&1 || { \
	  echo "docker isn't reachable. Start Rancher Desktop with Container Engine set to dockerd (moby)."; exit 1; }
	@$(KUBECTL) get nodes >/dev/null 2>&1 || { \
	  echo "Kubernetes context '$(KUBE_CONTEXT)' doesn't answer. Enable Kubernetes in Rancher Desktop."; exit 1; }
# The pods request about 4 GiB. Below an 8 GB VM some stay Pending, and
# `local-up --wait` would sit until its timeout instead of failing here.
	@mem=$$($(KUBECTL) get nodes -o jsonpath='{.items[0].status.allocatable.memory}'); \
	case "$$mem" in *Ki) [ "$${mem%Ki}" -ge $(MIN_NODE_MEMORY_KI) ] || { \
	  echo "The Rancher Desktop VM has $$mem of memory; the stack needs 8 GB. Preferences → Virtual Machine → Memory."; exit 1; };; esac
	@helm version --short 2>/dev/null | grep -q '^v4' || { \
	  echo "helm isn't v4. Put ~/.rd/bin on PATH (Rancher Desktop → Preferences → Application → Environment)."; exit 1; }
	@docker buildx version >/dev/null 2>&1 || { \
	  echo "docker buildx is missing; the Dockerfiles need BuildKit. Put ~/.rd/bin on PATH."; exit 1; }
	@echo "docker, $(KUBE_CONTEXT) and helm v4 OK"

local-images: local-check ## Build both app images into dockerd
	docker build -t $(BACKEND_IMAGE) backend/
	docker build -t $(FRONTEND_IMAGE) frontend/

# The first run has no Chart.lock yet, so it resolves and writes one; after
# that, the committed lock decides the exact versions.
local-deps: ## Download the dependency charts
	@if [ -f $(CHART)/Chart.lock ]; then \
	  echo "helm dependency build $(CHART)"; helm dependency build $(CHART); \
	else \
	  echo "helm dependency update $(CHART)"; helm dependency update $(CHART); \
	fi

local-up: local-check ## Install or upgrade the release
	@[ -f $(SECRETS) ] || { \
	  echo "$(SECRETS) is missing. Copy $(SECRETS).example to it and set real passwords."; exit 1; }
	@docker image inspect $(BACKEND_IMAGE) >/dev/null 2>&1 && docker image inspect $(FRONTEND_IMAGE) >/dev/null 2>&1 || { \
	  echo "An app image is missing. Run make local-images."; exit 1; }
	$(HELM) upgrade --install $(RELEASE) $(CHART) -n $(NAMESPACE) --create-namespace \
	  $(VALUES) $(IMAGE_IDS) --wait --timeout $(UP_TIMEOUT) \
	  || { $(MAKE) --no-print-directory local-why; exit 1; }

local-template: ## Print the manifests local-up would apply
	helm template $(RELEASE) $(CHART) -n $(NAMESPACE) $(VALUES) $(IMAGE_IDS)

local-lint: ## Lint the chart with the local values
	helm lint $(CHART) $(VALUES)

local-test: ## Run the helm test pods against the release
	$(HELM) test $(RELEASE) -n $(NAMESPACE) --logs

local-status: ## Show the release and its pods
	$(HELM) status $(RELEASE) -n $(NAMESPACE)
	$(KUBECTL) get pods -n $(NAMESPACE)

# helm --wait only says it timed out. This says which pods aren't Ready and
# why: a container's waiting reason (CrashLoopBackOff, ErrImagePull, …), the
# reason its last run ended (OOMKilled, Error, …), and the recent warnings.
local-why: ## Show which pods aren't Ready, and why
	@echo "Pods not Ready (pod phase; container: current state / how its last run ended):"
	@$(KUBECTL) get pods -n $(NAMESPACE) -o jsonpath='{range .items[?(@.status.phase!="Succeeded")]}{.metadata.name} {.status.phase}{range .status.containerStatuses[?(@.ready==false)]}{"\n    "}{.name}: {.state.waiting.reason}{.state.terminated.reason} / {.lastState.terminated.reason} (restarts: {.restartCount}){end}{"\n"}{end}' \
	  | awk '/^[^ ]/ { pod = $$0; if ($$2 != "Running") { print "  " pod; pod = "" } next } { if (pod) { print "  " pod; pod = "" } print }'
	@echo "Recent warnings:"
	@$(KUBECTL) get events -n $(NAMESPACE) --field-selector type=Warning --sort-by=.lastTimestamp \
	  -o custom-columns='OBJECT:.involvedObject.name,REASON:.reason,MESSAGE:.message' | tail -n 10

# Pauses the stack without uninstalling it: every workload goes to zero pods,
# the volumes stay, so the database, Grafana state and metrics/logs survive.
# Frees the VM's CPU and memory while Rancher Desktop keeps running.
local-stop: ## Stop every pod, keeping the data (local-start resumes)
	$(KUBECTL) scale deployment,statefulset --all --replicas=0 -n $(NAMESPACE)

# Every workload in the chart runs one replica, so "back to 1" is "as
# installed". `make local-up` would restore it too.
local-start: ## Start the pods local-stop stopped, and wait until they're Ready
	$(KUBECTL) scale deployment,statefulset --all --replicas=1 -n $(NAMESPACE)
	@for r in $$($(KUBECTL) get deployment,statefulset -n $(NAMESPACE) -o name); do \
	  $(KUBECTL) rollout status $$r -n $(NAMESPACE) --timeout $(UP_TIMEOUT) || { $(MAKE) --no-print-directory local-why; exit 1; }; \
	done

local-down: ## Uninstall and delete the namespace — deletes all data
	@echo "Deleting release $(RELEASE) and namespace $(NAMESPACE): the database, Grafana state and all metrics and logs go with it."
	$(HELM) uninstall $(RELEASE) -n $(NAMESPACE) --ignore-not-found --wait
	$(KUBECTL) delete namespace $(NAMESPACE) --ignore-not-found --wait
