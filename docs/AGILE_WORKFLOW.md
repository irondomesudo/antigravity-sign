# Agile Workflow

> Sprint process, Git branching, commit conventions, and Jira integration.

---

## Sprint Structure

| Aspect | Detail |
|--------|--------|
| Duration | 2 weeks |
| Standups | Daily, 15 min |
| Planning | First day of sprint |
| Retrospective | Last day of sprint |
| Velocity | Tracked via story points |

---

## Jira Board

```
┌─────────────┬─────────────┬─────────────┬─────────────┐
│   Backlog   │ In Progress │  In Review  │    Done     │
├─────────────┼─────────────┼─────────────┼─────────────┤
│ PROJ-156    │ PROJ-123    │ PROJ-145    │ PROJ-100    │
│ Rewrite XML │ Redis dedup │ Null payload│ Snowflake   │
│ schema v2   │ check       │ fix         │ ID gen      │
│             │             │             │             │
│ PROJ-170    │ PROJ-160    │             │ PROJ-098    │
│ K8s HPA     │ SonarQube   │             │ Docker      │
│ tuning      │ gate        │             │ multi-stage │
└─────────────┴─────────────┴─────────────┴─────────────┘
```

### Ticket Format

```
[PROJ-123] Add Redis dedup check to Validation Service

Type: Story
Priority: High
Story Points: 5
Sprint: Sprint 14

Acceptance Criteria:
- [ ] SHA-256 hash computed from payload
- [ ] Redis SETNX with 24h TTL
- [ ] 409 Conflict returned for duplicates
- [ ] Unit tests with Mockito
- [ ] Integration test with Testcontainers
```

---

## Git Branching (GitFlow)

```
main ─────────●─────────────────────●────── (production releases)
              │                     ↑
              │                     │ merge
              ↓                     │
develop ──●───●───●───●───●───●───●─●────── (integration branch)
          │       │       ↑       ↑
          │       │       │ merge │ merge
          │       ↓       │       │
          │   feature/    │       │
          │   PROJ-123-   │       │
          │   redis-dedup ●       │
          │                       │
          ↓                       │
      feature/                    │
      PROJ-145-                   │
      null-payload-fix ───────────●
```

### Branch Types

| Branch | Pattern | Purpose | Lifetime |
|--------|---------|---------|----------|
| `main` | `main` | Production only | Permanent |
| `develop` | `develop` | Integration branch | Permanent |
| `feature` | `feature/PROJ-{id}-{desc}` | Per Jira ticket | Per sprint |
| `release` | `release/1.x.x` | Release candidates | 1-2 weeks |
| `hotfix` | `hotfix/PROJ-{id}` | Production fixes | < 1 day |

### Branch Rules

- `main` — **Protected**. Requires 2 approvals + passing CI.
- `develop` — Requires 1 approval + passing CI.
- `feature/*` — No restrictions. Developer discretion.

---

## Commit Convention

Format: `type(scope): description [TICKET-ID]`

### Types

| Type | Description |
|------|-------------|
| `feat` | New feature |
| `fix` | Bug fix |
| `refactor` | Code restructure (no behavior change) |
| `perf` | Performance improvement |
| `test` | Adding/fixing tests |
| `docs` | Documentation only |
| `chore` | Build, CI, tooling |
| `style` | Formatting (no logic change) |

### Examples

```
feat(validation): add redis dedup check [PROJ-123]
fix(xml-gen): handle null payload in JAXB marshaller [PROJ-145]
perf(id-gen): optimize Snowflake sequence rollover [PROJ-152]
test(consumer): add Testcontainers integration test [PROJ-155]
chore(ci): add sonarqube quality gate [PROJ-160]
docs(api): update validation endpoint spec [PROJ-162]
refactor(validation): extract hash computation to utility [PROJ-165]
```

### Jenkins Auto-Transition

Jenkins CI reads the Jira ticket ID from the commit message and auto-transitions:
- **Commit pushed** → Ticket moves to "In Review"
- **Build passes** → Ticket stays "In Review"
- **Build fails** → Ticket moves back to "In Progress"
- **Merged to develop** → Ticket moves to "Done"

---

## Code Review Checklist

- [ ] Code follows established patterns
- [ ] Unit tests cover happy path + edge cases
- [ ] No hardcoded secrets or credentials
- [ ] API changes are backward compatible
- [ ] Logging is structured (requestId, traceId)
- [ ] Error handling is complete
- [ ] Javadoc on public methods
- [ ] SonarQube quality gate passes

---

## Release Process

### 1. Create Release Branch

```bash
git checkout develop
git pull
git checkout -b release/1.2.0
```

### 2. Version Bump

Update all `pom.xml` versions to `1.2.0`.

### 3. QA Testing

Deploy release branch to staging environment.

### 4. Merge to Main

```bash
git checkout main
git merge --no-ff release/1.2.0
git tag -a v1.2.0 -m "Release 1.2.0"
git push origin main --tags
```

### 5. Back-merge to Develop

```bash
git checkout develop
git merge --no-ff release/1.2.0
git push origin develop
```

### 6. Cleanup

```bash
git branch -d release/1.2.0
git push origin --delete release/1.2.0
```

---

## MNC Tool Mapping

| Category | Tool | Purpose |
|----------|------|---------|
| Source Control | GitHub Enterprise | Code hosting |
| CI/CD | Jenkins | Build + deploy pipeline |
| Artifact Registry | JFrog Artifactory | Maven + Docker images |
| K8s Platform | EKS / GKE | Container orchestration |
| Service Mesh | Istio | Traffic mgmt, mTLS |
| Observability | Grafana + Prometheus + Jaeger + ELK | Metrics, tracing, logs |
| Secrets | HashiCorp Vault | Credential management |
| API Gateway | Kong | Auth, rate limiting |
| Feature Flags | LaunchDarkly | Progressive rollouts |
| Schema Registry | Confluent | Kafka schema enforcement |
| Code Quality | SonarQube | Static analysis |
| Load Testing | k6 | Performance validation |
| Ticketing | Jira + Confluence | Project mgmt + docs |
