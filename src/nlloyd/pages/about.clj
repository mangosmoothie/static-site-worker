(ns nlloyd.pages.about
  (:require [nlloyd.pages.layout :as layout]))

(def texts
  {:intro "static-site-worker is deliberately tiny. It gives you three sharp tools and gets out of the way."
   :template-idea "We keep structure (layout, nav, footer, code-block helper) completely separate from the actual words and marketing copy. Each page ns exports a data map + a pure view function. No macros, no magic."
   :why-clojure "Because the REPL is still the best UI for building websites. Change a string, eval the form, watch the browser update. No webpack, no 400MB node_modules in prod."})

(defn about-view []
  [:div {:class "max-w-3xl mx-auto px-6 py-16 prose prose-slate"}
   [:h1 "About the tool"]
   [:p (:intro texts)]

   [:h2 "Templates & data separation"]
   [:p (:template-idea texts)]
   [:pre {:class "not-prose text-xs bg-slate-900 text-slate-200 p-4 rounded-xl"}
    "(def texts {:headline \"Ship faster\" :cta \"Get started\"})\n\n(defn view [t]\n  [:div\n   [:h1 (:headline t)]\n   [:button (:cta t)]])"]

   [:h2 "Why Clojure in 2026 for this job?"]
   [:p (:why-clojure texts)]
   [:ul
    [:li "One language from CLI to render fn to build script"]
    [:li "Immutable data = no surprises when you refactor a whole site"]
    [:li "Powerpack gives you a real DB during build (in-memory) and live reload for free"]
    [:li "The jar you ship (or the static files) is tiny"]]

   [:div {:class "mt-10 p-6 bg-teal-50 rounded-2xl text-sm"}
    "This very website is the living demo. Run it locally with "
    [:code "clj -M:serve ."] " and you are using the exact thing you are reading about."]])

(defn render [_ctx _page]
  (layout/layout {:title "About" :uri "/about" :content (about-view)}))