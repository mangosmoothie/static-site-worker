# Static Site Worker

Tools to help build static websites

## Prerequisites

- Java 11 or higher
- clj CLI tool (deps.edn)
- tailwindcss CLI tool

## HTML to Hiccup converter

Convert static HTML files to Clojure hiccup (for use with Powerpack):

    clj -M:convert input/index.html output/homepage.clj

## Live dev server (Powerpack + Tailwind)

    clj -M:serve <directory>     # full powerpack project (loads src/**/core.clj config)
    clj -M:serve path/to/page.clj # single file with (def page ...)

Starts live-reloading server on http://localhost:5050 with CSS watch.

## Static build (Powerpack export + Tailwind)

    clj -M:build

Produces a self-contained `dist/` folder with `index.html`, `/about/`, `/news/` and the minified Tailwind CSS. Ready to deploy anywhere.

This project itself is the demo — the three pages document the exact commands above and were built with the tool.
