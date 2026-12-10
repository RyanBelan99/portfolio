# 🗂️ Portfolio site

This site builds my portfolio from GitHub. Each of my public repositories
tagged with the `portfolio` topic becomes a project page, and the
repository's README is the page content. The site lists only public
repositories.

The design handles the following problems:

*   README-driven pages: editing a README updates its page, so there's no
    second copy of the content to maintain.
*   Webhook cache invalidation: a signed push webhook drops the cached copy of
    a README, so edits appear right away instead of after the cache expires.
*   Link previews for crawlers that run no JavaScript: the server writes each
    project's title, summary, and preview card into the page before sending
    it.
*   Untrusted README HTML: an allowlist sanitizer on the server and a strict
    Content Security Policy (CSP) in the browser form two layers of defense.

The site runs as three services behind Traefik, and its target host is a
[two-node k3s homelab](https://github.com/RyanBelan99/homelab).

<a id="status"></a>

## 🚧 Status

The site isn't deployed yet. The infrastructure, CI pipeline, and test suites
are in place, and I'm implementing the core request handling. The
following sections describe the design.

<a id="architecture"></a>

## 🧭 Architecture

The site uses Angular in front, Scala at the edge, and Java in the core. Traefik
sends `/api/`, `/webhooks/`, `/projects/`, and `/go/` to the gateway and
everything else to the web app.

```mermaid
flowchart LR
    browser([Browser]) --> traefik[Traefik]
    github([GitHub]) -- push webhook --> traefik
    traefik -- "/api, /webhooks, /projects/*, /go/*" --> gateway
    traefik -- "everything else" --> web
    gateway[gateway<br/>Scala · http4s] --> ps[project-service<br/>Java · Spring Boot]
    gateway -- "index.html (ETag)" --> web[web<br/>Angular · nginx]
    ps -- "REST, ETag" --> api([GitHub API])
```

In the diagram, `gateway` calls `project-service` for project data and fetches
the app's `index.html` file from `web`, using an ETag to skip unchanged copies.
`project-service` is the only service that calls the GitHub REST API, and it
sends ETags there too.

The repository holds one folder per service:

*   [`services/project-service`](services/project-service): the Java 25 and
    Spring Boot 4.2 service. It decides which repositories are projects,
    fetches their READMEs, renders the Markdown to sanitized HTML, and caches
    the results.
*   [`services/gateway`](services/gateway): the Scala 3.10 service, built on
    http4s 0.23 and Cats Effect. It serves the public API, receives GitHub
    webhooks, serves project pages with link-preview tags, and counts outbound
    link clicks and visit sources.
*   [`services/web`](services/web): the Angular 22 app, with signals and
    zoneless change detection, served by nginx. This is the site itself.

Three services is more than this traffic needs. The split matches the Angular,
Scala, and Java stack I work in professionally, and gives each boundary one
owner: `gateway` owns the public surface, including webhook signature checks,
link-preview tags, and the click and visit counts. `project-service` owns GitHub
access and README rendering. `web` owns the pages that people see.

<a id="readme-to-page"></a>

## 🔄 How a README reaches the page

The following steps take a README from GitHub to the browser:

1.  `project-service` lists the public repositories of the configured GitHub
    account and keeps the ones tagged `portfolio`. It fetches each README along
    with its ETag.
2.  After the cache time to live (TTL) expires, `project-service` asks again
    with an `If-None-Match` header. The TTL is 10 minutes by default. With
    `GITHUB_TOKEN` set, an unchanged README costs a `304` response, which
    GitHub doesn't count against the rate limit.
3.  `project-service` renders the GitHub-flavored Markdown and points relative
    links and images back at the repository. Because READMEs can contain raw
    HTML, it then passes the HTML through an allowlist sanitizer.
4.  `gateway` serves the result at `/api/projects/NAME`, where `NAME` is the
    repository name.
5.  A push to the repository sends a webhook that GitHub signs with a
    hash-based message authentication code (HMAC) using SHA-256. `gateway`
    checks the signature in constant time. It then asks `project-service` to
    drop its cached copy, so edits appear right away instead of after the TTL.
6.  `web` renders the page. Mermaid code blocks in the README become diagrams
    in the browser, as they do on GitHub.
7.  Link-preview crawlers such as LinkedIn and Slack don't run JavaScript. For
    `/projects/NAME`, `gateway` therefore serves the app's `index.html` file
    with the project's title, summary, and GitHub preview card already in the
    `<head>` element.

<a id="failure-behavior"></a>

## 🛡️ Failure behavior

When one part of the system is down, the others respond as follows:

*   GitHub is down: `project-service` keeps serving the last good list and
    READMEs. With nothing cached, it returns `502` with a problem-details body.
*   `project-service` is down: `gateway` returns `502` with a plain JSON error,
    never a stack trace.
*   `web` is down: pages under `/projects/NAME` still load from the gateway's
    cached copy of the app shell, if it has one. The home page doesn't load.

<a id="security"></a>

## 🔒 Security model

The browser trusts README HTML only because `project-service` sanitized it on
the server. A strict CSP with `script-src 'self'` on every page is the second
layer. The full policy is in the `services/web/nginx/security-headers.conf`
file, and `gateway` sends the same policy on the project pages it serves.

Mermaid loads lazily, only on pages that contain a diagram. The app bundles it
and the site serves it, so the `script-src 'self'` policy allows it without
exceptions. Mermaid runs at its `strict` security level, which sanitizes the
text in diagram labels.

The gateway redirects `/go/NAME` only to an absolute `http` or `https` URL
listed in its `OUTBOUND_LINKS` setting, never to a URL taken from the request.

<a id="observability"></a>

## 📈 Observability

Both backends serve Prometheus metrics, and the gateway counts clicks on
outbound links and visits by the site that sent them. The site sets no
cookies and records nothing about individual visitors, only counts. Traefik
never routes the metrics endpoints, so only Prometheus inside the cluster can
read them. For the endpoints and counters, see
[Health checks and metrics](docs/development.md#health-and-metrics).

<a id="run-locally"></a>

## 🚀 Run the site locally

To run the whole site from the production Dockerfiles, behind Traefik with the
site's path routing, you need Docker with Docker Compose.

1.  Create your local configuration from the example:

    ```shell
    cp .env.example .env
    ```

2.  Optional: to raise GitHub's rate limit, set `GITHUB_TOKEN` in the `.env`
    file.

3.  Build and start every service:

    ```shell
    docker compose up --build
    ```

    Compose starts four containers: the three services and a Traefik container
    that listens on port 8000.

4.  In a browser, go to `http://localhost:8000`.

Until the core request handling lands, the site starts but shows no projects.
The home page loads with an empty Projects section, and the gateway answers
`501 Not Implemented` for `/api/`, `/go/`, and `/projects/` URLs.

To run each service on its own, configure it, or run its tests, see the
[development guide](docs/development.md).

<a id="maintainer"></a>

## 👤 Maintainer

Maintained by [Ryan Belan](https://github.com/RyanBelan99).

<a id="license"></a>

## 📄 License

This project uses the [MIT License](LICENSE).

<a id="see-also"></a>

## 🔗 See also

*   [Development guide](docs/development.md)
*   [Homelab that the site targets](https://github.com/RyanBelan99/homelab)
