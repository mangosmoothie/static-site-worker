(ns nlloyd.core
  (:require [datomic-type-extensions.api :as d]
            [nlloyd.pages.about :as about]
            [nlloyd.pages.homepage :as home]
            [nlloyd.pages.news :as news]
            [powerpack.hiccup :as hiccup]))

(def schema-path "dev-resources/powerpack/minimal_schema.edn")

(def pages
  {"/"       home/render
   "/about/" about/render
   "/news/"  news/render})

(def config
  {:site/title          "static-site-worker"
   :datomic/schema-file schema-path
   :powerpack/build-dir "target/powerpack"
   :powerpack/source-dirs ["src"]
   :powerpack/resource-dirs ["public"]
   :powerpack/port 5050
   :powerpack/render-page
   (fn [ctx page]
     (if-let [render (get pages (:page/uri page))]
       (render ctx page)
       (hiccup/render-html [:html [:body [:h1 "Not found"]]])))
   :powerpack/on-started
   (fn [app]
     @(d/transact (:datomic/conn app)
        [{:page/uri "/"       :page/title "Home"      :page/kind :home}
         {:page/uri "/about/" :page/title "About"     :page/kind :about}
         {:page/uri "/news/"  :page/title "News 2026" :page/kind :news}]))})