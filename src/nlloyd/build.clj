(ns nlloyd.build
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [nlloyd.project :as project]
            [powerpack.export :as export])
  (:import (java.lang ProcessBuilder)))

(defn- build-tailwind! [out-file]
  (println "2. Building production Tailwind CSS into" out-file "...")
  (let [pb (doto (ProcessBuilder. ["tailwindcss"
                                   "-i" "input.css"
                                   "-o" out-file
                                   "--minify"
                                   "-c" "tailwind.config.mjs"])
             (.inheritIO))
        proc (.start pb)
        exit (.waitFor proc)]
    (when (not= 0 exit)
      (println "Tailwind build failed with exit" exit)
      (System/exit exit))))

(defn -main [& args]
  (let [arg (or (first args) ".")
        target (io/file arg)
        build-dir "dist"
        temp-assets-dir (io/file "target/build-assets")]
    (println "=== static-site-worker build ===")
    (when-not (.exists target)
      (println "ERROR: path does not exist:" arg)
      (System/exit 2))
    (let [cfg (if (.isDirectory target)
                (let [core (project/find-core-clj target)]
                  (println "Full project mode, loading:" (some-> core .getAbsolutePath))
                  (project/load-full-config core (.getAbsolutePath target)))
                (if (str/ends-with? (.getName target) ".clj")
                  (do
                    (println "Single webpage mode:" (.getAbsolutePath target))
                    (project/make-single-config target (.getAbsolutePath (io/file "."))))
                  (do
                    (println "ERROR: file must end with .clj")
                    (System/exit 3))))]
      (let [assets-dir (io/file "resources/public")]
        (.mkdirs assets-dir)
        (build-tailwind! (.getPath (io/file assets-dir "styles.css")))
        (let [cfg (assoc cfg :powerpack/build-dir build-dir)]
          (println "1. Exporting pages with Powerpack into" build-dir "...")
          (export/export! cfg)
          (println "3. Copying assets to" build-dir "...")
          (doseq [f (file-seq assets-dir)]
            (when (.isFile f)
              (let [rel-path (str/replace-first (.getPath f) (str (.getPath assets-dir) "/") "")
                    dest (io/file build-dir rel-path)]
                (.mkdirs (.getParentFile dest))
                (io/copy f dest))))
          (let [styles (io/file assets-dir "styles.css")]
            (when (.exists styles)
              (io/delete-file styles)))
          (println "✓ Build complete →" build-dir "(open" (str build-dir "/index.html") "in a browser)")
          (System/exit 0))))))