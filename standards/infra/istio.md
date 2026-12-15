# Istio

## Data plane

- Ambient mode. Namespaces with workloads join with `istio.io/dataplane-mode: ambient`. No sidecars.
- No waypoint until a workload needs an L7 policy inside the mesh. L7 rules (paths, methods, external
  authorization) live on the ingress gateway.
- ztunnel and istio-cni run on every node; count their memory in the node budget.

## mTLS

- ztunnel encrypts traffic between mesh workloads.
- PeerAuthentication stays PERMISSIVE while clients outside the mesh (Prometheus, probes) reach workloads in it.
  STRICT goes per namespace, only when no plaintext client of that namespace remains.

## Authorization

- Every app in `apps` has an AuthorizationPolicy with `action: ALLOW` and L4 `principals`: the gateway and the
  named callers, nothing else ([06-devops-homelab](../general/06-devops-homelab.md)).
- A workload that nobody calls gets an ALLOW policy without rules, which allows nothing.
- A client outside the mesh (Prometheus) has no identity to name. Admit it with `notPrincipals: ["*"]` limited to
  the port it needs; that refuses every mesh workload.
- A policy on a workload selector in an ambient namespace uses only L4 fields; ztunnel cannot enforce L7 fields
  and the rule would deny.
- Panels without their own login sit behind the identity provider through `ext_authz` on the gateway.

## Exposure

- Routes are Gateway API HTTPRoutes attached to the one gateway (`home-gateway` in `istio-ingress`).
- LAN hosts: `<app>.home.arpa` and `<app>.<domain>` through LAN DNS. Public access only through the Cloudflare
  tunnel, one host at a time, with the reason in the PR.
- Egress is open (`ALLOW_ANY`).
