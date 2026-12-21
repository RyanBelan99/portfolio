# 🛠️ Portfolio development guide

This guide is for developers working on the portfolio site's code. It covers
configuration, running each service, health checks and metrics, tests, code
conventions, CI, releases, and the work that remains.

<a id="prerequisites"></a>

## 📋 Prerequisites

Install the following tools:

*   Docker with Docker Compose, to run the whole site.
*   A Java 25 development kit, for `project-service` and `gateway`. CI uses
    Eclipse Temurin. `project-service` includes the Gradle wrapper, so you
    don't need to install Gradle.
*   sbt, for `gateway`. The build pins sbt 2.1.2 in the
    `services/gateway/project/build.properties` file.
*   Node.js and npm, for `web`. The `package.json` file pins npm 12.0.1, and
    CI and the container image use Node.js 26.

<a id="run-the-whole-site"></a>

## 🐳 Run the whole site

The `compose.yaml` file builds each service from its Dockerfile and runs it
behind a Traefik v3.8.0 container named `edge` on port 8000. The `edge`
container uses the path routing in the `dev/traefik-routes.yaml` file. From the
repository root, run the following commands:

```shell
cp .env.example .env
docker compose up --build
```

Then, in a browser, go to `http://localhost:8000`.

Until the [remaining work](#remaining-work) lands, the home page loads with an
empty Projects section, and the gateway answers `501 Not Implemented` for
`/api/`, `/go/`, and `/projects/` URLs.

<a id="run-each-service"></a>

## ▶️ Run each service on its own

To work on the code without building images, run each service directly. Use a
separate terminal for each and start them in the following order:

1.  Start `project-service` on port 8081, with plain-text logs:

    ```shell
    cd services/project-service && \
      GITHUB_USER=RyanBelan99 LOG_FORMAT= ./gradlew bootRun
    ```

2.  Start `gateway` on port 8080, pointed at `project-service` and the Angular
    dev server:

    ```shell
    cd services/gateway && \
      PROJECT_SERVICE_URL=http://localhost:8081 \
      WEB_URL=http://localhost:4200 \
      PUBLIC_URL=http://localhost:4200 \
      LOG_FORMAT=TEXT sbt run
    ```

3.  Start the Angular dev server on port 4200:

    ```shell
    cd services/web && npm start
    ```

    The dev server proxies only `/api` to the gateway on port 8080, as set in
    the `services/web/proxy.conf.json` file. Outbound links under `/go/` work
    only when the whole site runs under Docker Compose.

4.  In a browser, go to `http://localhost:4200`.

<a id="configuration"></a>

## ⚙️ Configuration

Each service reads its configuration from environment variables only.
`project-service` and `gateway` refuse to start when a required variable is
missing or invalid, and `gateway` reports every problem at once.

| Variable | Service | Required | Default | Purpose |
| --- | --- | --- | --- | --- |
| `GITHUB_USER` | `project-service` | Yes | None | Whose repositories to show. |
| `PORTFOLIO_TOPIC` | `project-service` | No | `portfolio` | The topic that selects repositories. |
| `GITHUB_TOKEN` | `project-service` | No | None | Raises GitHub's rate limit from 60 to 5000 requests per hour, and makes the `304` responses for unchanged READMEs free. Use a fine-grained token with no permissions. |
| `CACHE_TTL` | `project-service` | No | `10m` | How long to serve a cached list or README before asking GitHub again. |
| `GITHUB_API_URL` | `project-service` | No | `https://api.github.com` | The GitHub REST API base URL. |
| `PROJECT_SERVICE_URL` | `gateway` | Yes | None | The `project-service` base URL. |
| `WEB_URL` | `gateway` | Yes | None | The `web` base URL, which serves the app's `index.html` file. |
| `PUBLIC_URL` | `gateway` | Yes | None | The site's public address, for absolute links in link previews. Its host name also separates a new visit from a move between pages. |
| `GITHUB_WEBHOOK_SECRET` | `gateway` | No | None | Turns on `POST /webhooks/github`. Must match the secret on the GitHub webhook. |
| `OUTBOUND_LINKS` | `gateway` | No | None | Comma-separated `name=url` pairs: the outbound links that the gateway serves and counts at `/go/NAME`. Each URL must be an absolute `http` or `https` URL, and each name uses only lowercase letters, digits, and hyphens. Each name must also match a link in the `services/web/src/app/profile.ts` file. |
| `PORT` | All | No | `8081` for `project-service`, `8080` for `gateway` and `web` | The port to listen on. In `web`, nginx listens on it. |
| `LOG_FORMAT` | `project-service` | No | `ecs` | A Spring Boot structured logging format. The default writes Elastic Common Schema JSON. Set it to an empty value for plain-text logs. |
| `LOG_FORMAT` | `gateway` | No | `JSON` | The log output, `JSON` or `TEXT`. Set it to `TEXT` for plain-text logs. |

Under Docker Compose, the `.env` file supplies `GITHUB_USER`, `GITHUB_TOKEN`,
`PORTFOLIO_TOPIC`, `GITHUB_WEBHOOK_SECRET`, and `OUTBOUND_LINKS`. When
`OUTBOUND_LINKS` is unset, the `compose.yaml` file links `github` to the
my GitHub profile. The `compose.yaml` file also sets the gateway's three
URLs and both `LOG_FORMAT` values. It doesn't pass `CACHE_TTL` or
`GITHUB_API_URL`, so those keep their defaults.

<a id="health-and-metrics"></a>

## 📈 Health checks and metrics

Each service answers health checks for Kubernetes probes:

*   `project-service` serves the Spring Boot Actuator `/actuator/health`
    endpoint, which also holds the liveness and readiness groups.
*   `gateway` and `web` answer `/healthz`.

Two services serve Prometheus metrics:

*   `project-service` serves `/actuator/prometheus`, covering JVM memory,
    request counts and timings, and outgoing GitHub API calls.
*   `gateway` serves `/metrics` with two counters.
    `portfolio_link_clicks_total{link}` counts clicks on `/go/NAME` links, but
    not clicks from bots, which still get redirected.
    `portfolio_visits_total{source}` counts visits by the site that sent
    them, such as `hackernews`, `linkedin`, or `direct`. The Angular app
    reports each page load's referrer to `POST /api/visits`.

The counters hold counts only: no cookies and nothing about individual
visitors. Each label comes from a small, fixed set, never from request text,
so the number of time series stays bounded. The counts live in memory and
restart at zero when the gateway restarts, which Prometheus's `increase()` and
`rate()` functions handle. For example, the following query gives the clicks
per link over the past week:

```promql
sum by (link) (increase(portfolio_link_clicks_total[7d]))
```

Traefik never routes `/metrics` or any request to `project-service`, so only
Prometheus inside the cluster reads these endpoints.

<a id="run-the-tests"></a>

## 🧪 Run the tests

Run each service's tests from its folder:

| Service | Command | Covers |
| --- | --- | --- |
| `project-service` | `./gradlew test` | Markdown rendering and sanitizing, caching and ETag revalidation, stale-on-error, the HTTP API against a WireMock GitHub, and the probe and Prometheus endpoints. |
| `gateway` | `sbt test` | Config validation, including outbound links. Webhook signatures, including GitHub's published test vector. Link-preview tags and escaping. Outbound link redirects and bot filtering, visit sources, the Prometheus counters, and every route, including `/go/`, `/api/visits`, and `/metrics`. |
| `web` | `npm run test:ci` | The pages against a mocked API: project lists, empty lists, errors and retry, READMEs, in-page links, missing READMEs, and not found. Also Mermaid diagram rendering, visit reports, and relative times. Runs Vitest through `ng test`. |

<a id="code-conventions"></a>

## 📐 Code conventions

Formatting, naming, comments, docs, and pull requests follow my shared
[style guides](https://github.com/RyanBelan99/.github#style-guides), which
build on Google's. The following sections describe the design conventions that
all three services share.

<a id="layering"></a>

### Service layering

Every service uses the same three layers, so the code reads the same in all
three languages:

*   HTTP: maps requests and responses, nothing else. For example,
    `ProjectController`, `Routes`, and the Angular components.
*   Manager: owns the decisions and state, such as which repositories count as
    projects, what to cache, what a webhook means, and which clicks and visits
    to count. For example, `ProjectManager`, `ReadmeManager`,
    `WebhookManager`, `PageManager`, `LinkManager`, and `VisitManager`.
*   Client: talks to one other system and knows its formats, but nothing about
    the portfolio. For example, `GitHubClient`, `ProjectServiceClient`, and
    `ProjectApi`.

<a id="twelve-factor"></a>

### Twelve-factor design

The services follow the twelve-factor app methodology:

| Factor | How this project applies it |
| --- | --- |
| Codebase | One repository. Each service has its own folder, build, Dockerfile, and CI workflow, and ships independently. |
| Dependencies | Declared and pinned in the Gradle version catalog, `build.sbt`, and `package-lock.json`. |
| Config | Environment variables only. A service with a missing or invalid required variable fails at startup. |
| Backing services | GitHub and the other services are URLs in config. Tests swap in WireMock and stubs. |
| Build, release, run | CI builds one image per commit, tagged `sha-COMMIT`. A release adds a version tag to that image without rebuilding it. |
| Processes | Stateless. Caches and counters are in memory, and a restart starts them fresh. |
| Port binding | Each service listens on `$PORT`. |
| Concurrency | Scale by adding replicas. `project-service` uses virtual threads, and `gateway` uses Cats Effect fibers. |
| Disposability | `project-service` and `gateway` shut down gracefully on `SIGTERM`, giving in-flight requests up to 20 seconds. Both exit on out-of-memory errors. |
| Dev/prod parity | `compose.yaml` builds the same Dockerfiles as CI and runs them behind Traefik with the site's path routing. |
| Logs | One event stream on `stdout`. Logs are JSON by default and plain text locally. |
| Administrative processes | None needed, because there's no database or state to migrate. |

<a id="ci"></a>

## 🤖 CI

The `.github/workflows/ci.yml` workflow is the single entry point. It detects
which services a change touches and runs only their workflows. A version tag,
a new branch, or a change under `.github/` checks every service.

The workflow ends in one job, `CI passed`, which fails if any service job
fails or gets canceled. A skipped service counts as passing. `CI passed` is
the one status check that `main` requires, so a pull request never waits on a
check for a service it didn't change.

Every run also checks `README.md` and `docs/*.md` with the docs workflow that
my repositories share, from
[`RyanBelan99/.github`](https://github.com/RyanBelan99/.github). It uses Vale
for wording and markdownlint for formatting, both to Google's style guides.

CI does the following for each event:

*   Pull request: tests the changed services and builds their images without
    pushing them.
*   Push to `main`: does the same, then pushes each image to the GitHub
    Container Registry as `ghcr.io/OWNER/portfolio-SERVICE`. Each image gets
    two tags: `sha-COMMIT` and `latest`.
*   Push of a `v*` tag: tests every service, then releases each one whose
    tests pass. For details, see [Release a version](#release).

The service workflows, `project-service.yml`, `gateway.yml`, and `web.yml`,
each run two kinds of check:

*   Build checks: these must always pass. All three services compile their main
    and test code. `gateway` also checks formatting with scalafmt, and `web`
    checks formatting with Prettier and runs a production build.
*   Tests: while the workflow's `SPEC_REQUIRED` variable is `false`, a failing
    test only reports a warning, so work in progress can merge.

CI builds a service's image only when its tests pass, so it never publishes
unfinished code. Once all of a service's tests pass, `SPEC_REQUIRED` changes
to `true` in its workflow, and from then on a failing test fails the build
too.

CI builds images natively on arm64, the cluster's architecture, using
`ubuntu-24.04-arm` runners. Workflows pin every action to a commit SHA.
Dependabot updates the actions and the shared docs workflow weekly, grouped
into one pull request with the `ci` commit prefix. Releases from other
publishers wait out a 7-day cooldown first.

The container builds use the following base images:

*   `project-service` and `gateway`: built on `eclipse-temurin:25-jdk-noble` and
    run on `eclipse-temurin:25-jre-noble`. The `gateway` build downloads sbt
    2.1.2 and verifies it against a pinned checksum. `project-service` ships as
    a layered Spring Boot JAR.
*   `web`: built on `node:26-alpine3.24` and served by
    `nginxinc/nginx-unprivileged:1.31-alpine3.24`.

<a id="release"></a>

## 🚀 Release a version

Releases come only from `main`. To release, push a `v*` tag on a commit that's
already on `main`, for example:

```shell
git tag v1.2.3
git push origin v1.2.3
```

The tag runs CI for every service. A release re-tags an existing image: for
each service, the release job finds the last commit on `main` that changed the
service or the workflows, which is the commit `main` last built that service's
image from. It then adds the version, without the leading `v`, as an extra tag
on that `sha-COMMIT` image. Nothing is rebuilt, so what CI tested is what
ships, and a service the tagged commit didn't change still gets the version.

The release has the following limits:

*   A service's release runs only when its tests pass on the tag. While
    `SPEC_REQUIRED` is `false`, a service with failing tests gets no version
    tag, and CI still passes.
*   The release job runs in the `production` environment, which accepts only
    `v*` tags. The job fails when the tag's commit isn't on `main`.
*   The job fails when `main` never pushed an image for that commit, for
    example because the service's tests failed there. Only tested images ship.

<a id="remaining-work"></a>

## 🧩 Remaining work

Each service compiles, but some of its core code isn't written yet. A
`TODO(you)` comment marks each unimplemented piece. The tests are the
acceptance criteria: a service's suite passes once its remaining work lands.
The following command lists every marker:

```shell
grep -rn "TODO(you)" services \
  --include='*.java' --include='*.scala' --include='*.ts' --include='*.html'
```

Each service's tests use stubs, so the services don't block each other in
tests. Within a service, self-contained functions come first, then the clients
and managers that build on them, and last the routes and pages that expose
them. End to end, `gateway` needs a working `project-service`, and `web` needs
a working `gateway`. The unimplemented components, in a suggested order (self-contained
functions first, end-to-end wiring last), are:

1.  `gateway`: `PageManager.withMeta` and `PageManager.socialImage` write the
    project's link-preview tags into the app shell, escaping every value.
2.  `gateway`: `WebhookManager.handle` verifies the webhook signature in
    constant time and reads the push event.
3.  `gateway`: `LinkManager.click` and `LinkManager.isBot` redirect only to
    configured links and count clicks that don't come from bots.
    `VisitManager.record` and `VisitManager.source` turn a referrer into one
    of a fixed set of source labels and count it.
4.  `project-service`: `RepoLocation` and `MarkdownRenderer` resolve relative
    links and images against the repository while walking the Markdown
    syntax tree.
5.  `project-service`: `GitHubClient` and `Project.from` page through the
    configured account's repositories and fetch READMEs with conditional requests.
6.  `project-service`: `ReadmeManager`, `ProjectManager`, and
    `ProjectController` cache results for `CACHE_TTL`, serve stale data when
    GitHub is down, and expose the HTTP API.
7.  `gateway`: `ProjectServiceClient`, `WebClient`, `ProjectManager`, and
    `Routes` call the other services and serve the routes, including
    `/go/NAME` and `POST /api/visits`. They turn upstream failures into `502`
    responses.
8.  `web`: `renderDiagrams`, in the `services/web/src/app/shared/mermaid.ts`
    file, replaces each Mermaid code block with its diagram, one at a time,
    and leaves a broken diagram as code.
9.  `web`: `ProjectApi`, `ProjectManager`, and the project list and detail
    pages load data as signals with `rxResource` and render the README HTML.
    The project detail page calls `renderDiagrams` after the README is in the
    page.

The gateway's `build.sbt` file relaxes the unused-parameter and unused-private
compiler warnings, because the stubs leave parameters unused. Once the
gateway's remaining work lands, its compiler option changes to
`-Wunused:all`. After every area lands,
[running the whole site](#run-the-whole-site) checks it end to end.

<a id="see-also"></a>

## 🔗 See also

*   [Project README](../README.md)
*   [Shared standards and style guides](https://github.com/RyanBelan99/.github)
*   [Twelve-factor app methodology](https://12factor.net/)
