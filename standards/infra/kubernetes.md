# Kubernetes

## Cluster

- k3s with one server node and agents. One server means no control-plane HA: do not design for it.
- Nodes carry `homelab/node=<role>`. Architectures are mixed (`arm64` and `amd64`).
- Traefik is disabled. Traffic enters through the Gateway API gateway (see [istio.md](istio.md)).

## Images

- Every image is multi-arch `linux/amd64` + `linux/arm64`. An image with one architecture is pinned to matching
  nodes with `nodeSelector` `kubernetes.io/arch` and the reason is in the PR.
- Tags are pinned (semver or `main-<yyyyMMddHHmmss>-<sha7>`), never `latest` and never untagged
  ([06-devops-homelab](../general/06-devops-homelab.md)).

## Resources and placement

- Own workloads: memory request equals limit, a CPU request, no CPU limit
  ([06-devops-homelab](../general/06-devops-homelab.md)).
- Upstream charts keep their resource defaults unless they cause trouble. Each deviation from the rule above is
  recorded as an exception in the infra repo.
- A pod with a PersistentVolumeClaim has `nodeSelector` `homelab/node` and one replica, so it stays with its disk.
- A PodDisruptionBudget never blocks a drain: no `minAvailable` equal to the replica count.

## Security

- Own workloads: no `privileged`, `hostNetwork`, `hostPID`, `hostIPC` or `hostPath`. Node agents that need them
  (CNI, ztunnel, node exporters) are listed as exceptions with the reason.
- Pod: `runAsNonRoot: true`, a fixed non-root UID (10001), `seccompProfile: RuntimeDefault`.
- Container: `allowPrivilegeEscalation: false`, `readOnlyRootFilesystem: true` where the app allows,
  `capabilities.drop: [ALL]`, no added capabilities.
- One ServiceAccount per app, `automountServiceAccountToken: false` unless the app calls the Kubernetes API.
- Roles and ClusterRoles of own apps never use `*` in `verbs`, `resources` or `apiGroups`.
- No `kind: Secret` in git. Secrets come from Vault through an ExternalSecret
  ([06-devops-homelab](../general/06-devops-homelab.md)).

## Probes

- Readiness and liveness on every own workload; a startup probe when start takes longer than the liveness
  budget.
