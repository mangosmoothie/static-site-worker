(ns nlloyd.serve
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [nlloyd.project :as project]
            [powerpack.dev :as dev]))

(def ^:private tailwind-proc (atom nil))

(defn- start-tailwind! []
  (let [out-dir (io/file "target/dev-assets/public")
        css-out (io/file out-dir "styles.css")]
    (.mkdirs out-dir)
    (let [pb (doto (ProcessBuilder. ["tailwindcss"
                                     "-i" "input.css"
                                     "-o" (.getPath css-out)
                                     "--watch"
                                     "-c" "tailwind.config.mjs"])
               (.redirectErrorStream true))
          p (.start pb)]
      (reset! tailwind-proc p)
      (future
        (with-open [r (io/reader (.getInputStream p))]
          (doseq [ln (line-seq r)]
            (println "[tailwind]" ln))))
      (println "Tailwind watcher started -> target/dev-assets/public/styles.css")
      (print "Waiting for Tailwind to generate CSS...")
      (flush)
      (loop [attempts 0]
        (when-not (.exists css-out)
          (if (< attempts 100)
            (do
              (Thread/sleep 100)
              (recur (inc attempts)))
            (println "\nWarning: Tailwind CSS not generated after 10s"))))
      (println " Done.")
      p)))

(defn- stop-tailwind! []
  (when-let [p @tailwind-proc]
    (println "Stopping Tailwind...")
    (.destroy p)
    (reset! tailwind-proc nil)))

(defn -main [& args]
  (let [arg (or (first args) ".")
        defaulted? (nil? (first args))]
    (when defaulted?
      (println "No argument given — serving the built-in demo website from current directory"))
    (let [target (io/file arg)]
      (when-not (.exists target)
        (println "ERROR: path does not exist:" arg)
        (System/exit 2))
      (let [cfg (if (.isDirectory target)
                  (let [core (project/find-core-clj target)]
                    (println "Full powerpack project mode, loading:" (some-> core .getAbsolutePath))
                    (project/load-full-config core (.getAbsolutePath target)))
                  (if (str/ends-with? (.getName target) ".clj")
                    (do
                      (println "Single webpage mode:" (.getAbsolutePath target))
                      (project/make-single-config target (.getAbsolutePath (io/file "."))))
                    (do
                      (println "ERROR: file must end with .clj")
                      (System/exit 3))))]
        (.mkdirs (io/file "target/dev-assets/public"))
        (let [cfg (-> cfg
                         (assoc :powerpack/dev-assets-root-path "target/dev-assets/public")
                         (assoc :optimus/assets [{:public-dir "target/dev-assets/public"
                                                  :paths ["/styles.css"]}]))]
          (defmethod dev/configure! :default [] cfg)
          (start-tailwind!)
          (try
            (dev/start)
            (catch Exception e
              (stop-tailwind!)
              (throw e)))
          (.addShutdownHook (Runtime/getRuntime)
            (Thread. ^Runnable (fn []
                                 (stop-tailwind!)
                                 (dev/stop)
                                 (println "Powerpack stopped."))))
          (println "Live server at http://localhost:5050  (Ctrl-C to quit)")
          (while true
            (Thread/sleep 300000)))))))