# Flux and Helm

## GitOps

- Git is the source of truth. Every change goes through a PR. A manual `kubectl` change to an object Flux owns is
  for diagnosis only, and the next reconcile reverts it.
- Layers are Flux Kustomizations with `dependsOn`: platform (`infrastructure`) before `apps` before anything that
  needs both. Each own app is one Kustomization in `clusters/<cluster>/apps/`.
- CRDs a layer needs are installed by the layer before it, vendored in git when they come from a URL.
- Intervals: Kustomizations `10m`; HelmRepositories and other sources up to `24h`.

## Variables

- Flux substitutes only the variables of the `cluster-vars` ConfigMap, which Terraform writes.
- An object whose values contain `$` for its own templating sets `kustomize.toolkit.fluxcd.io/substitute:
  disabled`.
- An object that depends on an optional variable (for example a domain) must still apply when the variable is
  empty, or carry the annotation that makes Flux skip it.

## HelmRelease

- The chart version is a range within one major (`2.6.x` or `7.x`). A new major is a manual change of the range.
- `install.remediation.retries: -1` when the release waits for a secret or a dependency at first install.
- Non-secret values inline. Secret values come through `valuesFrom` or the chart's `existingSecret`, from an
  ExternalSecret.
- The chart's own ingress is off; routes are HTTPRoutes in the same file.

## Charts

- Own apps use one shared chart (`charts/app`). A new chart only for a workload the shared chart cannot express.
- Every chart, own or upstream, is rendered with the repo's values and the result is schema-validated and
  policy-checked before merge.
