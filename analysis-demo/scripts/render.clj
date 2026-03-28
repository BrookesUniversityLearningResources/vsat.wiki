(require '[clojure.java.io :as io]
         '[clojure.string :as str]
         '[babashka.fs :as fs]
         '[scicloj.clay.v2.api :as clay])

(defn normalize-gfm-output!
  [target-dir stem]
  (let [html-md-path (io/file target-dir (str stem ".html.md"))
        md-path (io/file target-dir (str stem ".md"))]
    (when (.exists html-md-path)
      (let [content (slurp html-md-path)
            stripped (-> content
                         (str/replace #"(?s)\A\s*(?:<style>.*?</style>\s*)+" "")
                         (str/replace #"(?s)\A\s*(?:<script .*?</script>\s*)+" "")
                         (str/replace #"(?s)\n*<div style=\"background-color:grey;height:2px;width:100%;\"></div>\n.*\z" "\n"))]
        (spit md-path stripped)
        (.delete html-md-path)))))

(defn copy-runtime-assets!
  [target-dir]
  (let [source (io/file "images")
        target (io/file target-dir "images")]
    (when (.exists source)
      (when (.exists target)
        (fs/delete-tree target))
      (fs/copy-tree source target {:replace-existing true}))))

(defn cleanup-render-support-files!
  [target-dir stem]
  (let [support-dir (io/file target-dir (str stem "_files"))]
    (when (.exists support-dir)
      (fs/delete-tree support-dir))))

(let [target-dir "rendered"]
  (.mkdirs (io/file target-dir))
  (clay/make! {:format [:quarto :gfm]
               :base-source-path "notebooks"
               :source-path "business_models_demo.clj"
               :base-target-path target-dir
               :flatten-targets false
               :keep-sync-root false
               :subdirs-to-sync ["images"]
               :hide-code true
               :hide-info-line true
               :hide-nils true
               :show false
               :browse false
               :run-quarto true})
  (normalize-gfm-output! target-dir "business_models_demo")
  (copy-runtime-assets! target-dir)
  (cleanup-render-support-files! target-dir "business_models_demo")
  (shutdown-agents))
