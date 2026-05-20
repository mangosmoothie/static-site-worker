(ns nlloyd.pages.homepage
  (:require [nlloyd.pages.layout :as layout]))

(defn homepage-view []
  [:div {:class "max-w-5xl mx-auto px-6 py-16"}
   [:div {:class "text-center"}
    [:h1 {:class "text-5xl font-semibold tracking-tight"} "static-site-worker"]
    [:p {:class "mt-4 text-xl text-slate-600"} "The tiny Clojure toolbelt for static sites: convert • serve • build"]
    [:div {:class "mt-8 flex justify-center gap-4"}
     [:a {:href "/about/" :class "px-6 py-3 bg-teal-700 text-white rounded-2xl"} "About the tool"]
     [:a {:href "/news/" :class "px-6 py-3 border rounded-2xl"} "Clojure in 2026"]]]
   [:div {:class "mt-16 grid md:grid-cols-3 gap-6"}
    [:div {:class "border rounded-3xl p-6"}
     [:div {:class "font-semibold"} "1. clj -M:convert"]
     [:p {:class "text-sm mt-2 text-slate-600"} "Turn HTML into editable hiccup."]]
    [:div {:class "border rounded-3xl p-6"}
     [:div {:class "font-semibold"} "2. clj -M:serve"]
     [:p {:class "text-sm mt-2 text-slate-600"} "Live-reload any Powerpack site or single file."]]
    [:div {:class "border rounded-3xl p-6"}
     [:div {:class "font-semibold"} "3. clj -M:build"]
     [:p {:class "text-sm mt-2 text-slate-600"} "Export a ready-to-deploy static site to dist/."]]]])

(defn render [_ctx _page]
  (layout/layout {:title "Home" :uri "/" :content (homepage-view)}))