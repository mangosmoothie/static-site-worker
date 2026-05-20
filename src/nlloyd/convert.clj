(ns nlloyd.convert
    (:require [hickory.core :as h]
      [clojure.java.io :as io]
      [clojure.pprint :as pp]
      [clojure.string :as str]))

(defn html->hiccup [html-str]
      (-> html-str
          h/parse
          h/as-hiccup))

(defn- blank-str? [x]
  (and (string? x) (str/blank? x)))

(defn- good-hiccup-child? [x]
  (or (string? x)
      (vector? x)
      (number? x)
      (keyword? x)
      (and (sequential? x) (not (map? x)))))

(defn- strip-whitespace [node]
  (cond
    (vector? node)
    (let [tag (first node)
          has-attrs? (map? (second node))
          attrs (if has-attrs? (second node) {})
          children (if has-attrs? (drop 2 node) (rest node))]
      (into [tag attrs]
            (comp (remove #(or (blank-str? %) (not (good-hiccup-child? %))))
                  (map strip-whitespace))
            children))
    (sequential? node)
    (into [] (comp (remove #(or (blank-str? %) (not (good-hiccup-child? %))))
                   (map strip-whitespace))
            node)
    :else node))

(defn clean-hiccup [hiccup]
  ;; Remove unnecessary :html/:head/:body wrappers if you just want the body content.
  ;; Also strips insignificant whitespace text nodes for cleaner output.
  (let [hiccup (strip-whitespace hiccup)]
    (if (and (vector? hiccup) (= :html (first hiccup)))
      (some #(when (and (vector? %) (= :body (first %)))
               (rest %))
            hiccup)
      hiccup)))

(defn html->hiccup-file
      "Usage:
  Simple:  clj -M:convert input/index.html output/homepage.clj
  Exec:    clj -X:convert :input \"input/index.html\" :output \"output/homepage.clj\""
      [{:keys [input output]}]
      (let [html   (slurp input)
            hiccup (clean-hiccup (html->hiccup html))
            ns-name (str "my-site.pages." (-> output io/file .getName (str/replace ".clj" "")))]
           (with-open [w (io/writer output)]
                      (binding [*out* w]
                               (println (str "(ns " ns-name ")"))
                               (println)
                               (println "(def page")
                               (pp/pprint hiccup)
                               (println ")"))))
      (println "✓ Converted" input "→" output))

;; For direct script use
(defn -main [& [input output]]
      (html->hiccup-file {:input input :output (or output (str/replace input ".html" ".clj"))}))