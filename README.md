<div align="center">
  <img src="docs/assets/img/deiividlogo.webp" alt="David Navarro logo" width="80" />
  <h1>David Navarro · Portfolio</h1>
  <p><strong>Senior Android developer · Kotlin Multiplatform · Applied AI</strong></p>
  <p>A portfolio written entirely in Kotlin with Compose Multiplatform, compiled to WebAssembly and shipped to GitHub Pages.</p>

  <p>
    <a href="https://github.com/Deiivid/Deiivid.github.io/actions/workflows/deploy.yml"><img alt="Build and deploy" src="https://github.com/Deiivid/Deiivid.github.io/actions/workflows/deploy.yml/badge.svg" /></a>
    <img alt="Kotlin 2.1.20" src="https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?logo=kotlin&logoColor=white" />
    <img alt="Compose Multiplatform 1.8.0" src="https://img.shields.io/badge/Compose%20Multiplatform-1.8.0-4285F4?logo=jetpackcompose&logoColor=white" />
    <img alt="Kotlin/Wasm" src="https://img.shields.io/badge/target-Kotlin%2FWasm-654FF0?logo=webassembly&logoColor=white" />
  </p>

  <p>
    <a href="https://deiivid.github.io/"><strong>Live site</strong></a>
    ·
    <a href="#architecture">Architecture</a>
    ·
    <a href="#delivery-pipeline">Delivery pipeline</a>
    ·
    <a href="#ai-assisted-workflow">AI-assisted workflow</a>
    ·
    <a href="#run-it-locally">Run it locally</a>
  </p>
</div>

<p align="center">
  <img src="docs/assets/img/portfolio-home.jpg" alt="Portfolio home: headline, calls to action and NeveraChef as featured project" width="920" />
</p>

## What it is

A portfolio built around real work rather than a list of skills. Every project has its own page with the problem, my contribution, one technical decision with the alternatives I discarded, a verifiable result and the tools used in context.

The interesting part is that there is no HTML/CSS front-end: the UI, routing, animation and accessibility are Kotlin code running on Compose Multiplatform for the web.

<p align="center">
  <img src="docs/assets/img/portfolio-case.jpg" alt="Project page for NeveraChef: problem, contribution, decision and tools" width="920" />
</p>

## Highlights

| | |
|---|---|
| **Case studies with their own address** | `#/proyectos/<slug>` deep links, browser back/forward, tab titles per project and scroll position kept when returning to the list. |
| **One codebase, three layouts** | Large desktop, compact (tablet / small laptop) and mobile compositions chosen from the available size. |
| **Motion with restraint** | Staggered entrances, a floating preview and a starfield background inspired by my Janus project. Everything freezes when the system asks for `prefers-reduced-motion`. |
| **Accessibility on a canvas** | Visible keyboard focus on every action, text contrast of at least 8.2:1 against the background, and a semantic HTML summary under the canvas for search engines and assistive tech. |
| **Content as data** | Projects live in one typed model (`PortfolioContent.kt`), so adding a case is data, not layout work. |

## Architecture

```mermaid
flowchart TB
  subgraph Browser["Browser"]
    HTML["index.html<br/>shell + semantic summary"]
    History["History API<br/>pushState · popstate · hashchange"]
    Media["matchMedia<br/>prefers-reduced-motion"]
    Clipboard["Clipboard API"]
  end

  subgraph WasmMain["wasmJsMain"]
    Main["main.kt<br/>ComposeViewport"]
    Host["BrowserPortfolioHost<br/>implements PortfolioHost"]
  end

  subgraph Common["commonMain (platform-agnostic)"]
    App["App<br/>route → screen"]
    Nav["PortfolioNavigation<br/>PortfolioRoute · PortfolioHost · LocalReducedMotion"]
    Content["PortfolioContent<br/>ProjectCase · Decision · ToolUse"]
    Home["Home layouts<br/>Desktop · Compact · Mobile"]
    Case["CaseDetailScreen"]
    Stars["Starfield"]
  end

  HTML --> Main --> App
  History <--> Host
  Media --> Host
  Clipboard <--> Host
  Host -- "route, reducedMotion" --> Nav
  Nav --> App
  App --> Home
  App --> Case
  Content --> Home
  Content --> Case
  Stars --> Home
  Stars --> Case
```

**Key decisions**

- **Browser APIs stay behind an interface.** `PortfolioHost` is defined in `commonMain`; only `BrowserPortfolioHost` touches the DOM through Kotlin/Wasm `js()` interop. The UI can run with `InMemoryPortfolioHost` anywhere else.
- **Hash routing, no router library.** A sealed `PortfolioRoute` (`Home`, `Case(slug)`) parsed from the URL hash is enough for a static host and keeps deep links working on GitHub Pages.
- **State hoisted above the route.** The list scroll state lives above the route switch, so opening a case and coming back lands where you were.
- **Reduced motion as a `CompositionLocal`.** Animations read `LocalReducedMotion`, fed live from `matchMedia`.

The full decision log, including the HTML-to-Compose migration, is in [`docs/migration/migration-decisions.md`](docs/migration/migration-decisions.md).

### Code map

| Path | Responsibility |
|---|---|
| [`composeApp/src/wasmJsMain/kotlin/main.kt`](composeApp/src/wasmJsMain/kotlin/main.kt) | Web entry point |
| [`composeApp/src/wasmJsMain/kotlin/BrowserPortfolioHost.kt`](composeApp/src/wasmJsMain/kotlin/BrowserPortfolioHost.kt) | History, reduced motion and clipboard via JS interop |
| [`composeApp/src/commonMain/kotlin/App.kt`](composeApp/src/commonMain/kotlin/App.kt) | App root, routing and compact layout |
| [`composeApp/src/commonMain/kotlin/DesktopPortfolio.kt`](composeApp/src/commonMain/kotlin/DesktopPortfolio.kt) | Large-desktop and mobile home |
| [`composeApp/src/commonMain/kotlin/CaseStudies.kt`](composeApp/src/commonMain/kotlin/CaseStudies.kt) | Featured case, project grid, "how I work" and the case page |
| [`composeApp/src/commonMain/kotlin/PortfolioContent.kt`](composeApp/src/commonMain/kotlin/PortfolioContent.kt) | Typed content: projects, decisions, tools |
| [`composeApp/src/commonMain/kotlin/PortfolioNavigation.kt`](composeApp/src/commonMain/kotlin/PortfolioNavigation.kt) | Routes, host contract, focus ring, reduced motion |
| [`composeApp/src/commonMain/kotlin/Starfield.kt`](composeApp/src/commonMain/kotlin/Starfield.kt) | Animated starfield background |
| [`composeApp/src/wasmJsMain/resources/index.html`](composeApp/src/wasmJsMain/resources/index.html) | HTML shell and semantic summary |

## Delivery pipeline

```mermaid
flowchart LR
  Issue["Issue<br/>scope + acceptance"] --> Branch["Feature branch"]
  Branch --> PR["Pull request"]
  PR --> Check["CI: production build<br/>+ bundle size report"]
  Check --> Review["Review"]
  Review --> Main["Merge to main"]
  Main --> Build["CI: production build"]
  Build --> Pages["Deploy to GitHub Pages"]
```

- Every pull request runs the production Wasm build as a check and writes a bundle-size table to the run summary. Nothing is deployed from a PR.
- A merge to `main` builds again and publishes to GitHub Pages through the official `upload-pages-artifact` / `deploy-pages` actions.
- Work is tracked as GitHub issues with acceptance criteria and closed with what was done and verified.

Workflow: [`.github/workflows/deploy.yml`](.github/workflows/deploy.yml)

## AI-assisted workflow

AI agents work in this repository as scoped collaborators, not as a free-form prompt dump. Each role has a contract, each recurring task has a workflow, and the guardrails live in the repo.

```mermaid
flowchart LR
  Brief["Brief / issue"] --> Arch["Architecture<br/>kmp-architect"]
  Arch --> UI["Implementation<br/>compose-ui-engineer"]
  UI --> Audit["UX / UI audit<br/>ux-ui-auditor"]
  Audit --> QA["QA / performance<br/>qa-performance"]
  QA --> Release["Release<br/>release-manager"]
  Release --> Pages["GitHub Pages"]

  Rules["AGENTS.md · .codex/"] -. guardrails .-> Arch
  Rules -. guardrails .-> UI
```

| Where | What |
|---|---|
| [`AGENTS.md`](AGENTS.md) | Repo rules every agent follows: scope, identity, what never gets committed |
| [`ai/agents/`](ai/agents/) | Role contracts: architecture, UI implementation, UX audit, QA/performance, release |
| [`ai/workflows/`](ai/workflows/) | Deterministic flows: `feature-from-brief`, `ui-parity-fix`, `release-to-pages` |
| [`ai/skills/`](ai/skills/) | Compact shared repo context |
| [`.codex/`](.codex/) | Prompts and skills for KMP, Compose Web and HTML-parity work |
| [`tools/mcp/`](tools/mcp/) | Local MCP catalog and config validation |

More detail in [`ai/README.md`](ai/README.md).

## Run it locally

Requirements: JDK 17+ and Gradle 9.

```bash
# Dev server with hot reload
gradle :composeApp:wasmJsBrowserDevelopmentRun

# Production bundle (what CI deploys)
gradle :composeApp:wasmJsBrowserDistribution
```

The production output is in `composeApp/build/dist/wasmJs/productionExecutable`. Serve it with any static server, for example:

```bash
python3 -m http.server 8080 -d composeApp/build/dist/wasmJs/productionExecutable
```

## Roadmap

- Real screenshots for every case study.
- Upgrade Compose Multiplatform when web accessibility semantics land, and drop the HTML summary workaround.
- Lighter hero imagery to cut time to first paint after the Wasm bundle.
