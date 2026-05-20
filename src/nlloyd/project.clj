(ns nlloyd.project
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [datomic-type-extensions.api :as d])
  (:import (java.io File)))

(defn find-core-clj [^File root]
  (let [src (io/file root "src")]
    (when (.isDirectory src)
      (->> (file-seq src)
           (filter (fn [^File f]
                     (and (.isFile f)
                          (= "core.clj" (.getName f)))))
           first))))

(defn extract-ns-sym [f]
  (when-let [content (slurp f)]
    (when-let [[_ ns-s] (re-find #"\(ns\s+([A-Za-z0-9_.*-]+)" content)]
      (symbol ns-s))))

(defn- absolutize [root p]
  (if (and p (string? p) (not (.isAbsolute (io/file p))))
    (.getAbsolutePath (io/file root p))
    p))

(defn- absolutize-config [root cfg]
  (let [singles [:datomic/schema-file :powerpack/build-dir :powerpack/content-dir
                 :powerpack/dev-assets-root-path :powerpack/live-reload-route]
        colls   [:powerpack/source-dirs :powerpack/resource-dirs]]
    (as-> cfg c
      (reduce (fn [m k] (if (k m) (assoc m k (absolutize root (k m))) m)) c singles)
      (reduce (fn [m k]
                (if (k m)
                  (assoc m k (mapv #(absolutize root %) (k m)))
                  m))
              c colls))))

(defn ensure-dirs! [cfg]
  (doseq [k [:powerpack/build-dir :powerpack/content-dir :powerpack/dev-assets-root-path]]
    (some-> (k cfg) (io/file) (.mkdirs)))
  (doseq [p (or (:powerpack/source-dirs cfg) [])]
    (.mkdirs (io/file p)))
  (doseq [p (or (:powerpack/resource-dirs cfg) [])]
    (.mkdirs (io/file p)))
  cfg)

(defn load-full-config [^File core-file ^String root]
  (when-not core-file
    (throw (ex-info "No core.clj found under src/ in project" {:root root})))
  (let [ns-sym (extract-ns-sym core-file)]
    (when-not ns-sym
      (throw (ex-info "Unable to parse ns declaration in core.clj" {:file core-file})))
    (load-file (.getAbsolutePath core-file))
    (require ns-sym :reload)
    (let [v (ns-resolve (the-ns ns-sym) 'config)]
      (when-not v
        (throw (ex-info "core module has no `config` var" {:ns ns-sym})))
      (->> @v
           (absolutize-config root)
           ensure-dirs!))))

(defn get-page-content [page-file]
  (let [ns-sym (extract-ns-sym page-file)]
    (load-file (.getAbsolutePath page-file))
    (if-let [v (and ns-sym (ns-resolve (the-ns ns-sym) 'page))]
      @v
      (slurp page-file))))

(defn render-single [content]
  (cond
    (string? content)
    (if (re-find #"(?i)<html" content)
      content
      [:html [:head [:meta {:charset "utf-8"}]
                    [:meta {:name "viewport" :content "width=device-width,initial-scale=1"}]
                    [:link {:rel "stylesheet" :href "/styles.css"}]
                    [:title "Live"]]
             [:body content]])

    (and (sequential? content) (string? (first content)))
    (str/join "" content)

    (and (vector? content) (= :html (first content)))
    content

    :else
    [:html [:head [:meta {:charset "utf-8"}]
                  [:meta {:name "viewport" :content "width=device-width,initial-scale=1"}]
                  [:link {:rel "stylesheet" :href "/styles.css"}]
                  [:title "Live"]]
           [:body content]]))

(defn make-single-config [^File page-file ^String root]
  (let [schema (.getAbsolutePath (io/file "dev-resources" "powerpack" "minimal_schema.edn"))
        dev-assets (.getAbsolutePath (io/file "target" "dev-assets"))
        build-dir (.getAbsolutePath (io/file "target" "powerpack-single"))
        page-file (if (.isAbsolute page-file)
                    page-file
                    (io/file root (.getPath page-file)))
        src-dir (or (some-> page-file .getAbsoluteFile .getParentFile .getAbsolutePath) root)
        content (get-page-content page-file)
        empty-content (.getAbsolutePath (doto (io/file "target" "empty-content") .mkdirs))]
    (ensure-dirs! {:site/title          "Single Webpage"
                   :datomic/schema-file schema
                   :powerpack/build-dir build-dir
                   :powerpack/content-dir empty-content
                   :powerpack/source-dirs [src-dir]
                   :powerpack/resource-dirs ["public"]
                   :powerpack/dev-assets-root-path dev-assets
                   :powerpack/port      5050
                   :powerpack/render-page (fn [_ _] (render-single content))
                   :powerpack/on-started (fn [app]
                                           @(d/transact (:datomic/conn app)
                                                        [{:page/uri "/"}]))})))
