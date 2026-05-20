(ns nlloyd.pages.layout
  (:require [powerpack.hiccup :as h]))

(defn nav-item [current-uri href label]
  (let [active? (= current-uri href)]
    [:a {:href href
         :class (str "px-4 py-2 rounded-md text-sm font-medium transition-colors "
                     (if active?
                       "bg-teal-600 text-white"
                       "text-slate-600 hover:text-teal-700 hover:bg-slate-100"))}
     label]))

(defn layout [data]
  (let [{:keys [title uri content]} data
        full-title (str title " | static-site-worker")]
    (h/render-html
     [:html {:lang "en" :class "scroll-smooth"}
      [:head
       [:meta {:charset "utf-8"}]
       [:meta {:name "viewport" :content "width=device-width, initial-scale=1"}]
       [:title full-title]
       [:link {:rel "stylesheet" :href "/styles.css"}]
       [:link {:rel "icon" :href "data:image/svg+xml,<svg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 100 100%22><text y=%22.9em%22 font-size=%2290%22>⚙️</text></svg>"}]]
      [:body {:class "bg-slate-50 text-slate-900 antialiased"}
       ;; top nav
       [:header {:class "sticky top-0 z-50 bg-white/95 backdrop-blur border-b border-slate-200"}
        [:div {:class "max-w-5xl mx-auto px-6 h-16 flex items-center justify-between"}
         [:a {:href "/" :class "flex items-center gap-2 font-semibold text-xl text-teal-700"}
          [:span "static-site-worker"]
          [:span {:class "text-xs font-mono bg-teal-100 text-teal-700 px-1.5 py-0.5 rounded"} "v2026"]]
         [:nav {:class "flex items-center gap-1"}
          (nav-item uri "/" "Home")
          (nav-item uri "/about/" "About")
          (nav-item uri "/news/" "News 2026")]]]

       ;; page content
       [:main content]

       ;; footer
       [:footer {:class "border-t border-slate-200 bg-white py-12"}
        [:div {:class "max-w-5xl mx-auto px-6 text-sm text-slate-500 flex flex-col md:flex-row gap-y-2 items-center justify-between"}
         [:div "Made with Clojure, Powerpack & Tailwind — " [:a {:href "https://github.com" :class "underline hover:text-teal-600"} "source on GitHub"]]
         [:div "© 2026 — Still shipping with joy"]]]

       ;; copy buttons (progressive enhancement)
       [:script "document.addEventListener('click',function(e){var b=e.target;if(b.dataset.copy){navigator.clipboard.writeText(b.dataset.copy).then(function(){b.textContent='Copied!';setTimeout(function(){b.textContent='Copy'},800)})}})"]]])))
