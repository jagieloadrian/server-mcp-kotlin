# Terraform

## Layout

- One root per concern: `terraform/<name>/main.tf` (for example `k3s`, `flux`, `cloudflare`). A module only when
  two roots share the same resources.
- Terraform owns what exists before Flux or outside the cluster: node install, Flux bootstrap, the `cluster-vars`
  ConfigMap, DNS and tunnels. Never a resource that Flux reconciles, and Flux never reconciles one of these.

## Versions

- `required_version` and every provider with a pessimistic constraint (`~> 5.29`).
- `.terraform.lock.hcl` is committed. Provider upgrades go through a PR that shows the lock file diff.

## Variables and outputs

- Every variable has a `type` and a `description`. Values with a known shape (host, IP, domain, CIDR) have a
  `validation` block.
- Secrets arrive as `sensitive = true` variables from the local `.env` (`TF_VAR_*`). Never in `.tf` files or in a
  `.tfvars` file in git.
- An output that carries a credential is `sensitive = true`.

## State and credentials

- State holds secrets in plain text. It stays local or in a private backend, ignored by git (`*.tfstate*`), and
  is never pasted into an issue, a PR or a chat. Saved plan files follow the same rule.
- Each provider token has the narrowest scope that works (for example a Cloudflare token limited to one zone and
  its tunnel).

## Changes

- `terraform fmt -check`, `terraform validate` and TFLint pass before a commit.
- `plan` before `apply`. A replacement or a destroy is named in the PR description with the reason.
- `apply`, `import` and state changes are run by the owner, never by an agent.
