(ns nlloyd.pages.news
  (:require [nlloyd.pages.layout :as layout]))

(def news-items
  [{:date "Jan 2026" :title "Clojure 1.13 ships with native virtual threads & faster core.async"
    :body "The core team landed a long-awaited integration that makes async workloads on the JVM feel instant. Existing code just got 30-40% faster in many workloads."}
   {:date "Feb 2026" :title "Powerpack 2026.2 — first class support for static marketing sites"
    :body "The library you are using right now became the de-facto choice for teams that want Clojure in their content pipeline without running a server at all."}
   {:date "Mar 2026" :title "Babashka 2.0 + new pod ecosystem reaches 1M downloads / month"
    :body "Scripting in Clojure is now the default for thousands of DevOps and data teams. The REPL starts in 7ms and talks to everything."}
   {:date "Apr 2026" :title "ClojureConf 2026: AI, WASM, and the joy of parentheses"
    :body "Record attendance. Talks ranged from using Clojure to orchestrate LLMs to compiling Reagent apps to WASM. The hallway track was pure joy — exactly the vibe that has kept the community healthy for 18 years."}
   {:date "2026" :title "Three Fortune 100 health systems and two global banks now have \"Clojure guilds\""
    :body "They cite the same reasons the rest of us do: the REPL, the small surface area, and the fact that a 5-person team can own a system that would otherwise need 25 people and 4 layers of YAML."}])

(defn news-card [{:keys [date title body]}]
  [:div {:class "border-l-4 border-teal-600 pl-6"}
   [:div {:class "text-xs uppercase tracking-[1.5px] text-teal-600 font-medium"} date]
   [:h3 {:class "font-semibold mt-1 text-xl"} title]
   [:p {:class "mt-2 text-slate-600"} body]])

(defn news-view []
  [:div {:class "max-w-4xl mx-auto px-6 py-16"}
   [:div {:class "max-w-xl"}
    [:div {:class "uppercase text-teal-600 text-xs tracking-[2px]"} "Community"]
    [:h1 {:class "text-5xl font-semibold tracking-tighter mt-2"} "Clojure is still going strong in 2026"]
    [:p {:class "mt-4 text-xl text-slate-600"} "The Clojure community just keeps getting better at what it has always been great at: building reliable, joyful software with no ceremony."]]

   [:div {:class "mt-12 grid gap-10"}
    (for [item news-items] (news-card item))]

   [:div {:class "mt-16 border-t pt-10 text-sm text-slate-600"}
    [:p "This site itself is proof. It was built with the exact tool you are learning about, using only Clojure, a couple of aliases, and Powerpack's export. No JavaScript framework. No 200kB of client bundle. Just data, functions, and a REPL."]
    [:p {:class "mt-4"} "That's the story of Clojure in 2026: the tools got sharper, the community got kinder, and the language stayed exactly the same beautiful, stable, powerful thing it was in 2007."]]])

(defn render [_ctx _page]
  (layout/layout {:title "News & 2026" :uri "/news" :content (news-view)}))