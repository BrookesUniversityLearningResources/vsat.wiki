(ns business-models-demo
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.string :as str]
            [scicloj.kindly.v4.kind :as kind]))

;; # VSAT Value Chains Demo
;;
;; This notebook is a proof-of-concept for a publishing pipeline where we:
;;
;; - author analysis in Clojure,
;; - render it through Clay,
;; - ask Quarto for GitHub Flavored Markdown,
;; - and publish generated markdown plus assets.
;;
;; The assumptions live in an external `EDN` file. That keeps inputs, model,
;; and prose separate, which is important once the scenarios start carrying more
;; than simple revenue assumptions.

(def assumptions
  (-> "assumptions.edn"
      slurp
      edn/read-string))

(def scenarios
  (:scenarios assumptions))

(def network-nodes
  (-> assumptions :value-network :nodes))

(def node-by-id
  (into {} (map (juxt :id identity) network-nodes)))

(def group-order
  [:central :capability :network :public])

(def group-label
  {:central "Central capture"
   :capability "Partner capability formation"
   :network "Network growth"
   :public "Public / ecosystem spillover"})

(def node-fill-by-group
  {:source "#E8EEF7"
   :central "#F4D6A0"
   :capability "#CFE9D6"
   :network "#D8E6F3"
   :public "#ECE7F6"})

(def edge-stroke-by-group
  {:source "#6B7280"
   :central "#B2793B"
   :capability "#3E8E58"
   :network "#4C78A8"
   :public "#8C6BB1"})

(defn pounds [n]
  (format "GBP %,d" (long (Math/round (double n)))))

(defn md-table [headers rows]
  (let [header-row (str "| " (str/join " | " headers) " |")
        rule-row (str "| " (str/join " | " (repeat (count headers) "---")) " |")
        body-rows (map (fn [row]
                         (str "| " (str/join " | " row) " |"))
                       rows)]
    (str/join "\n" (concat [header-row rule-row] body-rows))))

(defn svg-escape [s]
  (-> (str s)
      (str/replace "&" "&amp;")
      (str/replace "<" "&lt;")
      (str/replace ">" "&gt;")))

(defn slugify [s]
  (-> s
      str/lower-case
      (str/replace #"[^a-z0-9]+" "-")
      (str/replace #"(^-+|-+$)" "")))

(defn wrap-label [label]
  (let [parts (str/split label #" ")]
    (if (<= (count parts) 2)
      [(first parts) (when (= 2 (count parts)) (second parts))]
      (let [mid (int (Math/ceil (/ (count parts) 2.0)))]
        [(str/join " " (take mid parts))
         (str/join " " (drop mid parts))]))))

(defn scenario->financials
  [{:keys [software-clients software-price
           software-cost-per-client
           support-clients support-price
           support-cost-per-client
           consulting-engagements consulting-fee
           consulting-cost-per-engagement
           fixed-operating-cost
           organisations-engaged]
    :as scenario}]
  (let [software-revenue (* software-clients software-price)
        support-revenue (* support-clients support-price)
        consulting-revenue (* consulting-engagements consulting-fee)
        total (+ software-revenue support-revenue consulting-revenue)
        software-cost (* software-clients software-cost-per-client)
        support-cost (* support-clients support-cost-per-client)
        consulting-cost (* consulting-engagements consulting-cost-per-engagement)
        total-cost (+ fixed-operating-cost software-cost support-cost consulting-cost)
        operating-surplus (- total total-cost)
        operating-margin (if (zero? total) 0.0 (/ operating-surplus total))
        revenue-per-organisation
        (if (zero? organisations-engaged)
          0.0
          (/ total organisations-engaged))]
    (assoc scenario
           :software-revenue software-revenue
           :support-revenue support-revenue
           :consulting-revenue consulting-revenue
           :total total
           :software-cost software-cost
           :support-cost support-cost
           :consulting-cost consulting-cost
           :total-cost total-cost
           :operating-surplus operating-surplus
           :operating-margin operating-margin
           :revenue-per-organisation revenue-per-organisation
           :service-share
           (if (zero? total)
             0.0
             (/ (+ support-revenue consulting-revenue) total)))))

(defn scenario->value-dimensions
  [{:keys [value-flows] :as scenario}]
  (let [totals (reduce
                (fn [acc {:keys [to weight]}]
                  (let [group (-> to node-by-id :group)]
                    (if (contains? (set group-order) group)
                      (update acc group (fnil + 0) weight)
                      acc)))
                {:central 0 :capability 0 :network 0 :public 0}
                value-flows)]
    (assoc scenario
           :central-capture (:central totals)
           :local-capability-formation (:capability totals)
           :network-growth (:network totals)
           :public-spillover (:public totals))))

(def results
  (mapv (comp scenario->value-dimensions scenario->financials)
        scenarios))

(def revenue-chart-spec
  [{:label "Software" :key :software-revenue :fill "#4C78A8"}
   {:label "Support" :key :support-revenue :fill "#F58518"}
   {:label "Consulting" :key :consulting-revenue :fill "#54A24B"}])

(def cost-chart-spec
  [{:label "Fixed" :key :fixed-operating-cost :fill "#9D755D"}
   {:label "Software delivery" :key :software-cost :fill "#4C78A8"}
   {:label "Support delivery" :key :support-cost :fill "#F58518"}
   {:label "Consulting delivery" :key :consulting-cost :fill "#54A24B"}])

(defn write-stacked-bar-chart!
  [rows source-path title chart-spec total-key common-max]
  (let [file (io/file source-path)
        _ (.mkdirs (.getParentFile file))
        chart-width 520
        label-width 220
        right-gutter 120
        row-height 34
        title-y 28
        legend-y 44
        top-pad 72
        legend-gap 128
        bottom-pad 28
        width (+ label-width chart-width right-gutter)
        height (+ top-pad (* row-height (count rows)) bottom-pad)
        max-total (double (or common-max (apply max 1 (map total-key rows))))
        scale (fn [value] (* chart-width (/ (double value) max-total)))
        legend (apply str
                      (map-indexed
                       (fn [idx {:keys [label fill]}]
                         (let [x (+ label-width (* idx legend-gap))]
                           (str "<rect x=\"" x "\" y=\"" (- legend-y 12) "\" width=\"16\" height=\"16\" fill=\"" fill "\" />"
                                "<text x=\"" (+ x 24) "\" y=\"" legend-y "\" font-size=\"13\" fill=\"#333\">"
                                (svg-escape label)
                                "</text>")))
                       chart-spec))
        body (apply str
                    (map-indexed
                     (fn [idx row]
                       (let [y (+ top-pad (* idx row-height))
                             label-y (+ y 16)
                             total-value (total-key row)
                             total-x (+ label-width (scale total-value) 10)
                             segments (apply str
                                             (second
                                              (reduce
                                               (fn [[x acc] {:keys [key fill]}]
                                                 (let [segment-width (scale (key row))
                                                       rect (if (pos? segment-width)
                                                              (str "<rect x=\"" x "\" y=\"" y "\" width=\"" segment-width
                                                                   "\" height=\"20\" fill=\"" fill "\" />")
                                                              "")]
                                                   [(+ x segment-width) (conj acc rect)]))
                                               [label-width []]
                                               chart-spec)))]
                         (str "<text x=\"12\" y=\"" label-y "\" font-size=\"13\" fill=\"#333\">"
                              (svg-escape (:model row))
                              "</text>"
                              segments
                              "<text x=\"" total-x "\" y=\"" label-y "\" font-size=\"13\" fill=\"#333\">"
                              (svg-escape (pounds total-value))
                              "</text>")))
                     rows))
        svg (str "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" width "\" height=\"" height "\" viewBox=\"0 0 "
                 width " " height "\">"
                 "<rect width=\"100%\" height=\"100%\" fill=\"white\" />"
                 "<text x=\"12\" y=\"" title-y "\" font-size=\"18\" fill=\"#111\">"
                 (svg-escape title)
                 "</text>"
                 legend
                 body
                 "</svg>")]
    (spit file svg)))

(defn write-revenue-cost-surplus-chart!
  [rows source-path]
  (let [file (io/file source-path)
        _ (.mkdirs (.getParentFile file))
        width 900
        height 260
        margin-left 220
        margin-right 60
        top-pad 44
        row-gap 58
        bar-height 14
        plot-width (- width margin-left margin-right)
        max-value (double (apply max 1
                                 (mapcat (fn [{:keys [total total-cost]}]
                                           [total total-cost])
                                         rows)))
        scale (fn [value] (* plot-width (/ (double value) max-value)))
        body (apply str
                    (map-indexed
                     (fn [idx {:keys [model total total-cost operating-surplus operating-margin]}]
                       (let [base-y (+ top-pad (* idx row-gap))
                             revenue-y base-y
                             cost-y (+ base-y 20)
                             revenue-width (scale total)
                             cost-width (scale total-cost)
                             label-y (+ base-y 12)]
                         (str "<text x=\"12\" y=\"" label-y "\" font-size=\"13\" fill=\"#222\">"
                              (svg-escape model)
                              "</text>"
                              "<rect x=\"" margin-left "\" y=\"" revenue-y "\" width=\"" revenue-width "\" height=\"" bar-height "\" fill=\"#4C78A8\" />"
                              "<rect x=\"" margin-left "\" y=\"" cost-y "\" width=\"" cost-width "\" height=\"" bar-height "\" fill=\"#9D755D\" />"
                              "<text x=\"" (+ margin-left revenue-width 8) "\" y=\"" (+ revenue-y 11) "\" font-size=\"11\" fill=\"#333\">Revenue "
                              (svg-escape (pounds total))
                              "</text>"
                              "<text x=\"" (+ margin-left cost-width 8) "\" y=\"" (+ cost-y 11) "\" font-size=\"11\" fill=\"#333\">Cost "
                              (svg-escape (pounds total-cost))
                              "</text>"
                              "<text x=\"" (- width 8) "\" y=\"" (+ base-y 12) "\" text-anchor=\"end\" font-size=\"12\" fill=\"#111\">Surplus "
                              (svg-escape (pounds operating-surplus))
                              " (" (format "%.0f%%" (* 100.0 operating-margin)) ")</text>")))
                     rows))
        svg (str "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" width "\" height=\"" height "\" viewBox=\"0 0 "
                 width " " height "\">"
                 "<rect width=\"100%\" height=\"100%\" fill=\"white\" />"
                 "<text x=\"12\" y=\"24\" font-size=\"18\" fill=\"#111\">Revenue, cost, and operating surplus</text>"
                 "<rect x=\"" margin-left "\" y=\"10\" width=\"16\" height=\"12\" fill=\"#4C78A8\" />"
                 "<text x=\"" (+ margin-left 22) "\" y=\"20\" font-size=\"12\" fill=\"#333\">Revenue</text>"
                 "<rect x=\"" (+ margin-left 110) "\" y=\"10\" width=\"16\" height=\"12\" fill=\"#9D755D\" />"
                 "<text x=\"" (+ margin-left 132) "\" y=\"20\" font-size=\"12\" fill=\"#333\">Cost</text>"
                 body
                 "</svg>")]
    (spit file svg)))

(defn write-tradeoff-chart!
  [rows source-path]
  (let [file (io/file source-path)
        _ (.mkdirs (.getParentFile file))
        width 860
        height 360
        margin-left 88
        margin-right 48
        margin-top 60
        margin-bottom 56
        plot-width (- width margin-left margin-right)
        plot-height (- height margin-top margin-bottom)
        min-x 0.0
        max-x (double (apply max 1 (map :total rows)))
        min-y 0.0
        max-y (double (apply max 1 (map :local-capability-formation rows)))
        max-radius-base (double (apply max 1 (map :public-spillover rows)))
        scale-x (fn [value]
                  (+ margin-left (* plot-width (/ (- (double value) min-x)
                                                 (- max-x min-x)))))
        scale-y (fn [value]
                  (- height margin-bottom
                     (* plot-height (/ (- (double value) min-y)
                                       (- max-y min-y)))))
        radius (fn [value]
                 (+ 6 (* 18 (/ (Math/sqrt (double value))
                               (Math/sqrt max-radius-base)))))
        x-ticks (range 0 5)
        y-step (max 1 (int (Math/ceil (/ max-y 5))))
        y-ticks (range 0 (inc (int max-y)) y-step)
        grid-lines-x
        (apply str
               (for [i x-ticks
                     :let [value (* i (/ max-x 4.0))
                           x (scale-x value)]]
                 (str "<line x1=\"" x "\" y1=\"" margin-top "\" x2=\"" x "\" y2=\""
                      (- height margin-bottom) "\" stroke=\"#e5e7eb\" />"
                      "<text x=\"" x "\" y=\"" (- height 20) "\" text-anchor=\"middle\" font-size=\"12\" fill=\"#555\">"
                      (svg-escape (pounds value))
                      "</text>")))
        grid-lines-y
        (apply str
               (for [value y-ticks
                     :let [y (scale-y value)]]
                 (str "<line x1=\"" margin-left "\" y1=\"" y "\" x2=\"" (- width margin-right)
                      "\" y2=\"" y "\" stroke=\"#e5e7eb\" />"
                      "<text x=\"68\" y=\"" (+ y 4) "\" text-anchor=\"end\" font-size=\"12\" fill=\"#555\">"
                      value
                      "</text>")))
        points
        (apply str
               (for [{:keys [model total local-capability-formation public-spillover network-growth]} rows
                     :let [x (scale-x total)
                           y (scale-y local-capability-formation)
                           r (radius public-spillover)
                           place-left? (> (+ x r 140) (- width margin-right))
                           label-x (if place-left? (- x r 8) (+ x r 8))
                           label-anchor (if place-left? "end" "start")]]
                 (str "<circle cx=\"" x "\" cy=\"" y "\" r=\"" r "\" fill=\"#4C78A8\" fill-opacity=\"0.65\" stroke=\"#1f2937\" />"
                      "<text x=\"" label-x "\" y=\"" (- y 4) "\" text-anchor=\"" label-anchor "\" font-size=\"12\" fill=\"#222\">"
                      (svg-escape model)
                      "</text>"
                      "<text x=\"" label-x "\" y=\"" (+ y 12) "\" text-anchor=\"" label-anchor "\" font-size=\"11\" fill=\"#555\">"
                      "Public spillover: " public-spillover ", network: " network-growth
                      "</text>")))
        svg (str "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" width "\" height=\"" height "\" viewBox=\"0 0 "
                 width " " height "\">"
                 "<rect width=\"100%\" height=\"100%\" fill=\"white\" />"
                 "<text x=\"12\" y=\"28\" font-size=\"18\" fill=\"#111\">Revenue vs local capability formation</text>"
                 "<text x=\"12\" y=\"46\" font-size=\"12\" fill=\"#555\">Bubble size shows public / ecosystem spillover</text>"
                 grid-lines-x
                 grid-lines-y
                 "<line x1=\"" margin-left "\" y1=\"" (- height margin-bottom) "\" x2=\"" (- width margin-right)
                 "\" y2=\"" (- height margin-bottom) "\" stroke=\"#111\" />"
                 "<line x1=\"" margin-left "\" y1=\"" margin-top "\" x2=\"" margin-left "\" y2=\""
                 (- height margin-bottom) "\" stroke=\"#111\" />"
                 "<text x=\"" (/ width 2) "\" y=\"" (- height 8) "\" text-anchor=\"middle\" font-size=\"13\" fill=\"#111\">Annual revenue</text>"
                 "<text x=\"22\" y=\"" (/ height 2) "\" transform=\"rotate(-90 22 "
                 (/ height 2) ")\" text-anchor=\"middle\" font-size=\"13\" fill=\"#111\">Partner capability formation</text>"
                 points
                 "</svg>")]
    (spit file svg)))

(defn clip-to-boundary
  "Given a center point and direction, return the point on the rectangle boundary."
  [cx cy dx dy hw hh]
  (if (and (zero? (double dx)) (zero? (double dy)))
    [cx cy]
    (let [tx (if (zero? (double dx)) Double/MAX_VALUE (/ hw (Math/abs (double dx))))
          ty (if (zero? (double dy)) Double/MAX_VALUE (/ hh (Math/abs (double dy))))
          t (min tx ty)]
      [(+ (double cx) (* t (double dx)))
       (+ (double cy) (* t (double dy)))])))

(defn write-value-flow-diagram!
  [nodes scenario source-path]
  (let [file (io/file source-path)
        _ (.mkdirs (.getParentFile file))
        width 900
        height 390
        node-width 148
        node-height 42
        nodes-by-id (into {} (map (juxt :id identity) nodes))
        hw (/ node-width 2.0)
        hh (/ node-height 2.0)
        edge-width (fn [weight] (+ 1.5 (* 1.15 weight)))
        edge-color (fn [to]
                     (-> to nodes-by-id :group edge-stroke-by-group))
        marker (str "<defs><marker id=\"arrow\" markerWidth=\"10\" markerHeight=\"8\" refX=\"10\" refY=\"4\" orient=\"auto\" markerUnits=\"userSpaceOnUse\">"
                    "<path d=\"M0,0 L0,8 L10,4 z\" fill=\"#666\" /></marker></defs>")
        edges (apply str
                     (for [{:keys [from to weight]} (sort-by :weight (:value-flows scenario))
                           :let [{x1 :x y1 :y} (from nodes-by-id)
                                 {x2 :x y2 :y} (to nodes-by-id)
                                 dx (- x2 x1) dy (- y2 y1)
                                 [sx sy] (clip-to-boundary x1 y1 dx dy hw hh)
                                 [tx ty] (clip-to-boundary x2 y2 (- dx) (- dy) (+ hw 2) (+ hh 2))]]
                       (str "<line x1=\"" sx "\" y1=\"" sy "\" x2=\"" tx "\" y2=\"" ty
                            "\" stroke=\"" (edge-color to) "\" stroke-width=\"" (edge-width weight)
                            "\" stroke-opacity=\"0.55\" marker-end=\"url(#arrow)\" />")))
        node-svg (apply str
                        (for [{:keys [id label x y group]} nodes
                              :let [[line1 line2] (wrap-label label)
                                    left (- x (/ node-width 2))
                                    top (- y (/ node-height 2))
                                    fill (group node-fill-by-group)]]
                          (str "<rect x=\"" left "\" y=\"" top "\" rx=\"10\" ry=\"10\" width=\"" node-width
                               "\" height=\"" node-height "\" fill=\"" fill "\" stroke=\"#4b5563\" />"
                               "<text x=\"" x "\" y=\"" (- y 2) "\" text-anchor=\"middle\" font-size=\"12\" fill=\"#111\">"
                               (svg-escape line1)
                               "</text>"
                               (if line2
                                 (str "<text x=\"" x "\" y=\"" (+ y 14) "\" text-anchor=\"middle\" font-size=\"12\" fill=\"#111\">"
                                      (svg-escape line2)
                                      "</text>")
                                 ""))))
        legend (apply str
                      (map-indexed
                       (fn [idx group]
                         (let [x (+ 16 (* idx 170))
                               fill (group node-fill-by-group)]
                           (str "<rect x=\"" x "\" y=\"354\" width=\"16\" height=\"12\" fill=\"" fill "\" stroke=\"#4b5563\" />"
                                "<text x=\"" (+ x 22) "\" y=\"364\" font-size=\"11\" fill=\"#333\">"
                                (svg-escape (group-label group))
                                "</text>")))
                       group-order))
        subtitle (str "Central capture " (:central-capture scenario)
                      " | Partner capability " (:local-capability-formation scenario)
                      " | Network " (:network-growth scenario)
                      " | Public spillover " (:public-spillover scenario))
        svg (str "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" width "\" height=\"" height "\" viewBox=\"0 0 "
                 width " " height "\">"
                 "<rect width=\"100%\" height=\"100%\" fill=\"white\" />"
                 marker
                 "<text x=\"12\" y=\"24\" font-size=\"18\" fill=\"#111\">"
                 (svg-escape (:model scenario))
                 "</text>"
                 "<text x=\"12\" y=\"44\" font-size=\"12\" fill=\"#555\">"
                 (svg-escape subtitle)
                 "</text>"
                 edges
                 node-svg
                 legend
                 "</svg>")]
    (spit file svg)))

(def chart-source-path "images/business-models-revenue-mix.svg")
(def chart-target-path "images/business-models-revenue-mix.svg")
(def cost-chart-source-path "images/business-models-cost-mix.svg")
(def cost-chart-target-path "images/business-models-cost-mix.svg")
(def surplus-chart-source-path "images/business-models-surplus.svg")
(def surplus-chart-target-path "images/business-models-surplus.svg")
(def tradeoff-chart-source-path "images/business-models-tradeoff.svg")
(def tradeoff-chart-target-path "images/business-models-tradeoff.svg")

(def common-financial-max
  (double (apply max 1
                 (mapcat (fn [{:keys [total total-cost]}]
                           [total total-cost])
                         results))))

(def scenario-diagrams
  (mapv (fn [scenario]
          {:model (:model scenario)
           :target-path (str "images/value-flow-" (slugify (:model scenario)) ".svg")
           :source-path (str "images/value-flow-" (slugify (:model scenario)) ".svg")})
        results))

^:kindly/hide-code
(write-stacked-bar-chart! results
                         chart-source-path
                         "Illustrative annual revenue mix by model"
                         revenue-chart-spec
                         :total
                         common-financial-max)

^:kindly/hide-code
(write-stacked-bar-chart! results
                         cost-chart-source-path
                         "Illustrative annual operating cost mix by model"
                         cost-chart-spec
                         :total-cost
                         common-financial-max)

^:kindly/hide-code
(write-revenue-cost-surplus-chart! results surplus-chart-source-path)

^:kindly/hide-code
(write-tradeoff-chart! results tradeoff-chart-source-path)

^:kindly/hide-code
(doseq [[scenario {:keys [source-path]}] (map vector results scenario-diagrams)]
  (write-value-flow-diagram! network-nodes scenario source-path))

^:kindly/hide-code
(kind/md
 (str "**Assumptions file:** `analysis-demo/assumptions.edn`\n\n"
      (:description assumptions)))

;; ## Assumptions

^:kindly/hide-code
(kind/md
 (md-table
  ["Model" "Software clients" "Software price" "Support clients" "Support price" "Consulting engagements" "Consulting fee"]
  (map (fn [{:keys [model software-clients software-price support-clients support-price consulting-engagements consulting-fee]}]
         [model
          (str software-clients)
          (pounds software-price)
          (str support-clients)
          (pounds support-price)
          (str consulting-engagements)
          (pounds consulting-fee)])
       scenarios)))

;; ## Cost assumptions

^:kindly/hide-code
(kind/md
 (md-table
  ["Model" "Fixed operating cost" "Software cost / client" "Support cost / client" "Consulting cost / engagement"]
  (map (fn [{:keys [model fixed-operating-cost software-cost-per-client support-cost-per-client consulting-cost-per-engagement]}]
         [model
          (pounds fixed-operating-cost)
          (pounds software-cost-per-client)
          (pounds support-cost-per-client)
          (pounds consulting-cost-per-engagement)])
       scenarios)))

;; ## Scenario framing

^:kindly/hide-code
(kind/md
 (md-table
  ["Model" "Interpretation"]
  (map (fn [{:keys [model comment]}]
         [model comment])
       scenarios)))

;; ## Non-financial covariates

^:kindly/hide-code
(kind/md
 (md-table
  ["Model" "Organisations engaged" "Stewards trained" "Active facilitators" "Sustained installations" "Federated links"]
  (map (fn [{:keys [model organisations-engaged stewards-trained active-facilitators sustained-installations federated-links]}]
         [model
          (str organisations-engaged)
          (str stewards-trained)
          (str active-facilitators)
          (str sustained-installations)
          (str federated-links)])
       scenarios)))

;; ## Aggregated financial results

^:kindly/hide-code
(kind/md
 (md-table
  ["Model" "Total revenue" "Total cost" "Operating surplus" "Operating margin" "Service share" "Revenue per organisation"]
  (map (fn [{:keys [model total total-cost operating-surplus operating-margin service-share revenue-per-organisation]}]
         [model
          (pounds total)
          (pounds total-cost)
          (pounds operating-surplus)
          (format "%.0f%%" (* 100.0 operating-margin))
          (format "%.0f%%" (* 100.0 service-share))
          (pounds revenue-per-organisation)])
       results)))

;; ## Derived value dimensions

^:kindly/hide-code
(kind/md
 (md-table
  ["Model" "Central capture" "Partner capability formation" "Network growth" "Public / ecosystem spillover"]
  (map (fn [{:keys [model central-capture local-capability-formation network-growth public-spillover]}]
         [model
          (str central-capture)
          (str local-capability-formation)
          (str network-growth)
          (str public-spillover)])
       results)))

;; ## Financial mix plot

^:kindly/hide-code
(kind/md
 (str "![Illustrative annual revenue mix](" chart-target-path ")"))

;; ## Cost mix plot

^:kindly/hide-code
(kind/md
 (str "![Illustrative annual operating cost mix](" cost-chart-target-path ")"))

;; ## Revenue, cost, and surplus

^:kindly/hide-code
(kind/md
 (str "![Revenue, cost, and operating surplus](" surplus-chart-target-path ")"))

;; ## Tradeoff plot

^:kindly/hide-code
(kind/md
 (str "![Revenue versus local capability formation](" tradeoff-chart-target-path ")"))

;; ## Value flow diagrams

^:kindly/hide-code
(kind/md
 (str/join
  "\n\n"
  (map (fn [{:keys [model target-path]}]
         (str "### " model "\n\n"
              "![" model " value flow](" target-path ")"))
       scenario-diagrams)))

;; ## Reading the output
;;
;; This version of the demo is less dependent on a single abstract score. The
;; explicit `value-flows` make it possible to ask where value is created,
;; captured, distributed, or allowed to spill over into a wider network. The
;; diagrams are still illustrative, but they are at least inspectable and open
;; to revision in a way that a hidden scalar is not.

;; ---
;; # Prior predictive model
;;
;; The point estimates above are useful summaries but they hide uncertainty.
;; This section forward-samples from explicit priors on two kinds of quantity:
;;
;; - **Volume priors** (Poisson): how many clients or engagements materialise.
;;   These are market outcomes, not design choices, so they are genuinely uncertain.
;; - **Value-flow weight priors** (Gamma, CV ≈ 30%): how strongly each link in
;;   the value network carries value. These are author-assigned in the point model;
;;   the priors express that the true strengths are uncertain around those estimates.
;;
;; Prices, cost-per-unit, and fixed operating costs remain deterministic: they
;; are design parameters that the team controls.
;;
;; This is a *prior predictive* check — no observations are conditioned on.
;; When pilot data arrives, the same model structure can be handed to a
;; posterior inference engine (Inferme, Stan, or Anglican) to update beliefs.

(require '[fastmath.random :as fr])

(def n-mc-samples 5000)

(defn poisson-prior [lambda]
  (when (pos? lambda)
    (fr/distribution :poisson {:p lambda})))

(defn gamma-prior
  "Gamma with given mean and coefficient of variation."
  [mean cv]
  (let [shape (/ 1.0 (* cv cv))
        scale (* mean cv cv)]
    (fr/distribution :gamma {:shape shape :scale scale})))

(defn draw-volume [prior point-estimate]
  (if prior
    (long (Math/round (double (fr/sample prior))))
    (long point-estimate)))

(defn forward-sample-scenario
  "One draw from a scenario's prior predictive distribution."
  [{:keys [software-clients software-price software-cost-per-client
           support-clients support-price support-cost-per-client
           consulting-engagements consulting-fee consulting-cost-per-engagement
           fixed-operating-cost organisations-engaged
           value-flows]}]
  (let [n-sw (draw-volume (poisson-prior software-clients) software-clients)
        n-su (draw-volume (poisson-prior support-clients) support-clients)
        n-co (draw-volume (poisson-prior consulting-engagements) consulting-engagements)
        sw-rev (* n-sw software-price)
        su-rev (* n-su support-price)
        co-rev (* n-co consulting-fee)
        total (+ sw-rev su-rev co-rev)
        total-cost (+ fixed-operating-cost
                      (* n-sw software-cost-per-client)
                      (* n-su support-cost-per-client)
                      (* n-co consulting-cost-per-engagement))
        surplus (- total total-cost)
        sampled-flows (mapv (fn [{:keys [weight] :as flow}]
                              (assoc flow :weight
                                     (fr/sample (gamma-prior (max 0.5 weight) 0.3))))
                            value-flows)
        dims (reduce
               (fn [acc {:keys [to weight]}]
                 (let [grp (-> to node-by-id :group)]
                   (if (contains? (set group-order) grp)
                     (update acc grp (fnil + 0.0) weight)
                     acc)))
               {:central 0.0 :capability 0.0 :network 0.0 :public 0.0}
               sampled-flows)]
    {:total-revenue (double total)
     :total-cost (double total-cost)
     :operating-surplus (double surplus)
     :central-capture (:central dims)
     :local-capability-formation (:capability dims)
     :network-growth (:network dims)
     :public-spillover (:public dims)}))

(def mc-results
  (mapv (fn [scenario]
          {:model (:model scenario)
           :samples (vec (repeatedly n-mc-samples
                                     #(forward-sample-scenario scenario)))})
        scenarios))

(defn pctl [sorted-values p]
  (let [idx (min (int (* (count sorted-values) (/ p 100.0)))
                 (dec (count sorted-values)))]
    (nth sorted-values idx)))

(defn summarize-key [samples k]
  (let [values (vec (sort (mapv k samples)))]
    {:mean (/ (reduce + 0.0 values) (count values))
     :median (pctl values 50)
     :p10 (pctl values 10)
     :p90 (pctl values 90)
     :p025 (pctl values 2.5)
     :p975 (pctl values 97.5)}))

;; ## Prior predictive summary — financials

^:kindly/hide-code
(kind/md
 (md-table
  ["Model" "Revenue (median)" "Revenue (80% CI)" "Surplus (median)" "Surplus (80% CI)"]
  (map (fn [{:keys [model samples]}]
         (let [rev (summarize-key samples :total-revenue)
               sur (summarize-key samples :operating-surplus)]
           [model
            (pounds (:median rev))
            (str (pounds (:p10 rev)) " – " (pounds (:p90 rev)))
            (pounds (:median sur))
            (str (pounds (:p10 sur)) " – " (pounds (:p90 sur)))]))
       mc-results)))

;; ## Prior predictive summary — value dimensions

^:kindly/hide-code
(kind/md
 (md-table
  ["Model" "Partner capability (median)" "Partner capability (80% CI)"
   "Public spillover (median)" "Public spillover (80% CI)"]
  (map (fn [{:keys [model samples]}]
         (let [cap (summarize-key samples :local-capability-formation)
               pub (summarize-key samples :public-spillover)]
           [model
            (format "%.1f" (:median cap))
            (format "%.1f – %.1f" (:p10 cap) (:p90 cap))
            (format "%.1f" (:median pub))
            (format "%.1f – %.1f" (:p10 pub) (:p90 pub))]))
       mc-results)))

;; ## Surplus distribution

(def surplus-chart-path "images/bayesian-surplus-distribution.svg")

^:kindly/hide-code
(let [file (io/file surplus-chart-path)
      _ (.mkdirs (.getParentFile file))
      width 900
      height 240
      margin-left 220
      margin-right 80
      top-pad 52
      row-height 52
      all-surplus (mapcat (fn [{:keys [samples]}]
                            (map :operating-surplus samples))
                          mc-results)
      x-min (double (min 0 (apply min all-surplus)))
      x-max (double (apply max all-surplus))
      scale-x (fn [v] (+ margin-left (* (- width margin-left margin-right)
                                        (/ (- (double v) x-min) (- x-max x-min)))))
      zero-x (scale-x 0)
      body (apply str
             (map-indexed
               (fn [idx {:keys [model samples]}]
                 (let [values (vec (sort (mapv :operating-surplus samples)))
                       p10 (pctl values 10) p25 (pctl values 25)
                       p50 (pctl values 50) p75 (pctl values 75)
                       p90 (pctl values 90)
                       y (+ top-pad (* idx row-height))
                       box-y (+ y 2) box-h 20
                       mid-y (+ box-y 10)]
                   (str "<text x=\"12\" y=\"" (+ y 16) "\" font-size=\"13\" fill=\"#222\">"
                        (svg-escape model) "</text>"
                        ;; whisker
                        "<line x1=\"" (scale-x p10) "\" y1=\"" mid-y
                        "\" x2=\"" (scale-x p90) "\" y2=\"" mid-y
                        "\" stroke=\"#4b5563\" stroke-width=\"1.5\" />"
                        ;; whisker caps
                        "<line x1=\"" (scale-x p10) "\" y1=\"" box-y
                        "\" x2=\"" (scale-x p10) "\" y2=\"" (+ box-y box-h)
                        "\" stroke=\"#4b5563\" stroke-width=\"1.5\" />"
                        "<line x1=\"" (scale-x p90) "\" y1=\"" box-y
                        "\" x2=\"" (scale-x p90) "\" y2=\"" (+ box-y box-h)
                        "\" stroke=\"#4b5563\" stroke-width=\"1.5\" />"
                        ;; box
                        "<rect x=\"" (scale-x p25) "\" y=\"" box-y
                        "\" width=\"" (- (scale-x p75) (scale-x p25))
                        "\" height=\"" box-h "\" fill=\"#4C78A8\" fill-opacity=\"0.4\" stroke=\"#4b5563\" />"
                        ;; median
                        "<line x1=\"" (scale-x p50) "\" y1=\"" box-y
                        "\" x2=\"" (scale-x p50) "\" y2=\"" (+ box-y box-h)
                        "\" stroke=\"#1f2937\" stroke-width=\"2\" />"
                        ;; label
                        "<text x=\"" (scale-x p50) "\" y=\"" (+ box-y box-h 14)
                        "\" text-anchor=\"middle\" font-size=\"10\" fill=\"#555\">"
                        (svg-escape (pounds (long p50))) "</text>")))
               mc-results))
      svg (str "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" width "\" height=\"" height
               "\" viewBox=\"0 0 " width " " height "\">"
               "<rect width=\"100%\" height=\"100%\" fill=\"white\" />"
               "<text x=\"12\" y=\"24\" font-size=\"18\" fill=\"#111\">"
               "Operating surplus distribution (prior predictive)</text>"
               "<text x=\"12\" y=\"40\" font-size=\"12\" fill=\"#555\">"
               "Box: 25th\u201375th percentile | Whiskers: 10th\u201390th | Line: median | Dashed red: break-even</text>"
               "<line x1=\"" zero-x "\" y1=\"" (- top-pad 4)
               "\" x2=\"" zero-x "\" y2=\"" (+ top-pad (* (count mc-results) row-height))
               "\" stroke=\"#dc2626\" stroke-width=\"1\" stroke-dasharray=\"4,3\" />"
               body
               "</svg>")]
  (spit file svg))

^:kindly/hide-code
(kind/md
 (str "![Surplus distribution](" surplus-chart-path ")"))

;; ## Revenue versus local capability (prior predictive)

(def tradeoff-mc-path "images/bayesian-tradeoff.svg")

^:kindly/hide-code
(let [file (io/file tradeoff-mc-path)
      _ (.mkdirs (.getParentFile file))
      width 860
      height 400
      margin-left 88
      margin-right 48
      margin-top 60
      margin-bottom 56
      plot-width (- width margin-left margin-right)
      plot-height (- height margin-top margin-bottom)
      all-rev (mapcat (fn [{:keys [samples]}] (map :total-revenue samples)) mc-results)
      all-cap (mapcat (fn [{:keys [samples]}] (map :local-capability-formation samples)) mc-results)
      x-max (double (apply max 1 all-rev))
      y-max (double (apply max 1 all-cap))
      scale-x (fn [v] (+ margin-left (* plot-width (/ (double v) x-max))))
      scale-y (fn [v] (- height margin-bottom (* plot-height (/ (double v) y-max))))
      colors ["#4C78A8" "#F58518" "#E45756"]
      n-render 400
      ;; scatter points (subsample for SVG size)
      points (apply str
               (map-indexed
                 (fn [idx {:keys [samples]}]
                   (let [subset (take n-render (shuffle samples))
                         color (nth colors idx)]
                     (apply str
                       (map (fn [s]
                              (str "<circle cx=\"" (scale-x (:total-revenue s))
                                   "\" cy=\"" (scale-y (:local-capability-formation s))
                                   "\" r=\"2\" fill=\"" color "\" fill-opacity=\"0.12\" />"))
                            subset))))
                 mc-results))
      ;; median markers with labels
      medians (apply str
                (map-indexed
                  (fn [idx {:keys [model samples]}]
                    (let [rev-med (:median (summarize-key samples :total-revenue))
                          cap-med (:median (summarize-key samples :local-capability-formation))
                          color (nth colors idx)
                          x (scale-x rev-med)
                          y (scale-y cap-med)
                          place-left? (> (+ x 160) (- width margin-right))
                          lx (if place-left? (- x 10) (+ x 10))
                          anchor (if place-left? "end" "start")]
                      (str "<circle cx=\"" x "\" cy=\"" y
                           "\" r=\"6\" fill=\"" color "\" stroke=\"#1f2937\" stroke-width=\"1.5\" />"
                           "<text x=\"" lx "\" y=\"" (- y 4)
                           "\" text-anchor=\"" anchor "\" font-size=\"11\" fill=\"#222\">"
                           (svg-escape model) "</text>")))
                  mc-results))
      ;; simple grid
      x-step (/ x-max 4.0)
      y-step (max 1.0 (* y-max 0.2))
      grid-x (apply str
               (for [i (range 5)
                     :let [v (* i x-step) x (scale-x v)]]
                 (str "<line x1=\"" x "\" y1=\"" margin-top "\" x2=\"" x "\" y2=\""
                      (- height margin-bottom) "\" stroke=\"#e5e7eb\" />"
                      "<text x=\"" x "\" y=\"" (- height 20) "\" text-anchor=\"middle\" font-size=\"12\" fill=\"#555\">"
                      (svg-escape (pounds v)) "</text>")))
      grid-y (apply str
               (for [i (range 6)
                     :let [v (* i y-step) y (scale-y v)]]
                 (str "<line x1=\"" margin-left "\" y1=\"" y "\" x2=\"" (- width margin-right)
                      "\" y2=\"" y "\" stroke=\"#e5e7eb\" />"
                      "<text x=\"68\" y=\"" (+ y 4) "\" text-anchor=\"end\" font-size=\"12\" fill=\"#555\">"
                      (format "%.0f" v) "</text>")))
      svg (str "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" width "\" height=\"" height
               "\" viewBox=\"0 0 " width " " height "\">"
               "<rect width=\"100%\" height=\"100%\" fill=\"white\" />"
               "<text x=\"12\" y=\"28\" font-size=\"18\" fill=\"#111\">"
               "Revenue vs local capability (prior predictive)</text>"
               "<text x=\"12\" y=\"46\" font-size=\"12\" fill=\"#555\">"
               "Each dot is one forward sample; filled circle is the median</text>"
               grid-x grid-y
               "<line x1=\"" margin-left "\" y1=\"" (- height margin-bottom)
               "\" x2=\"" (- width margin-right) "\" y2=\"" (- height margin-bottom) "\" stroke=\"#111\" />"
               "<line x1=\"" margin-left "\" y1=\"" margin-top "\" x2=\"" margin-left
               "\" y2=\"" (- height margin-bottom) "\" stroke=\"#111\" />"
               "<text x=\"" (/ width 2) "\" y=\"" (- height 8)
               "\" text-anchor=\"middle\" font-size=\"13\" fill=\"#111\">Annual revenue</text>"
               "<text x=\"22\" y=\"" (/ height 2) "\" transform=\"rotate(-90 22 " (/ height 2)
               ")\" text-anchor=\"middle\" font-size=\"13\" fill=\"#111\">Partner capability formation</text>"
               points medians
               "</svg>")]
  (spit file svg))

^:kindly/hide-code
(kind/md
 (str "![Revenue vs local capability (prior predictive)](" tradeoff-mc-path ")"))

;; ## Unified value-network figure
;;
;; Three panels showing the same ten-node graph under each scenario.
;; Edge thickness encodes mean flow weight; opacity encodes certainty
;; (inverse CV). Colour encodes destination category.

(def unified-palette
  {:source-fill "#E8E8E8" :source-stroke "#888888"
   :central-fill "#F2E5C4" :central-stroke "#D4A843"
   :capability-fill "#D0E8D6" :capability-stroke "#4A8C6F"
   :network-fill "#D0DDE8" :network-stroke "#4A6F8C"
   :public-fill "#E0D6E8" :public-stroke "#7B5EA7"})

(def compact-nodes
  [{:id :open-platform     :label "Platform"      :x 45  :y 70   :group :source}
   {:id :enterprise-offer  :label "Enterprise"    :x 45  :y 190  :group :source}
   {:id :paid-services     :label "Services"      :x 135 :y 70   :group :source}
   {:id :team-revenue      :label "Revenue"       :x 210 :y 28   :group :central}
   {:id :local-stewards    :label "Stewards"      :x 210 :y 88   :group :capability}
   {:id :local-facilitators :label "Facilitators" :x 210 :y 148  :group :capability}
   {:id :sustained-installations :label "Installations" :x 210 :y 218 :group :capability}
   {:id :federated-network :label "Federation"    :x 268 :y 62   :group :network}
   {:id :community-benefit :label "Community"     :x 268 :y 148  :group :public}
   {:id :ecosystem-spillover :label "Spillover"   :x 268 :y 228  :group :public}])

(def compact-by-id (into {} (map (juxt :id identity) compact-nodes)))

(defn unified-edge-color [to-id]
  (let [grp (:group (compact-by-id to-id))]
    (get {:source "#888888" :central "#D4A843" :capability "#4A8C6F"
          :network "#4A6F8C" :public "#7B5EA7"} grp "#888888")))

(defn unified-node-fill [grp]
  (get {:source "#E8E8E8" :central "#F2E5C4" :capability "#D0E8D6"
        :network "#D0DDE8" :public "#E0D6E8"} grp "#E8E8E8"))

(def scenario-colors ["#4C78A8" "#F58518" "#E45756"])

(defn write-unified-value-network! [scenarios source-path]
  (let [file (io/file source-path)
        _ (.mkdirs (.getParentFile file))
        panel-w 280 panel-h 270
        gap 15 top-pad 16 bottom-pad 48 right-pad 30
        width (+ (* 3 panel-w) (* 2 gap) right-pad)
        height (+ top-pad panel-h bottom-pad)
        nr 13 ;; node radius
        max-weight (apply max (mapcat (fn [s] (map :weight (:value-flows s))) scenarios))
        edge-w (fn [w] (+ 0.8 (* 4.0 (/ (double w) (double max-weight)))))
        edge-opacity (fn [w] (+ 0.25 (* 0.45 (/ (double w) (double max-weight)))))
        panels
        (apply str
          (map-indexed
            (fn [pidx scenario]
              (let [ox (+ (* pidx (+ panel-w gap)))
                    oy top-pad
                    flows (:value-flows scenario)
                    ;; Build set of all edges present
                    flow-set (set (map (fn [{:keys [from to]}] [from to]) flows))
                    flow-map (into {} (map (fn [{:keys [from to weight]}] [[from to] weight]) flows))
                    ;; All possible edges from all scenarios
                    all-edges (distinct (mapcat (fn [s] (map (fn [{:keys [from to]}] [from to]) (:value-flows s))) scenarios))
                    edges-svg
                    (apply str
                      (for [[from to] all-edges
                            :let [w (get flow-map [from to] 0)
                                  {x1 :x y1 :y} (compact-by-id from)
                                  {x2 :x y2 :y} (compact-by-id to)
                                  active? (pos? w)]]
                        (if active?
                          (str "<line x1=\"" (+ ox x1) "\" y1=\"" (+ oy y1)
                               "\" x2=\"" (+ ox x2) "\" y2=\"" (+ oy y2)
                               "\" stroke=\"" (unified-edge-color to)
                               "\" stroke-width=\"" (edge-w w)
                               "\" stroke-opacity=\"" (edge-opacity w)
                               "\" />"  )
                          (str "<line x1=\"" (+ ox x1) "\" y1=\"" (+ oy y1)
                               "\" x2=\"" (+ ox x2) "\" y2=\"" (+ oy y2)
                               "\" stroke=\"#CCCCCC\" stroke-width=\"0.5\""
                               " stroke-opacity=\"0.3\" stroke-dasharray=\"3,4\" />"))))
                    nodes-svg
                    (apply str
                      (for [{:keys [id label x y group]} compact-nodes
                            :let [cx (+ ox x) cy (+ oy y)
                                  fill (unified-node-fill group)
                                  stroke (get {:source "#999" :central "#D4A843" :capability "#4A8C6F"
                                               :network "#4A6F8C" :public "#7B5EA7"} group "#999")]]
                        (str "<circle cx=\"" cx "\" cy=\"" cy "\" r=\"" nr
                             "\" fill=\"" fill "\" stroke=\"" stroke "\" stroke-width=\"1.2\" />"
                             "<text x=\"" cx "\" y=\"" (+ cy nr 11)
                             "\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"9\" fill=\"#222\">"
                             (svg-escape label) "</text>")))
                    scolor (nth scenario-colors pidx)
                    title-cx (+ ox (/ panel-w 2))
                    title-y (+ oy panel-h 18)
                    title-svg
                    (str "<circle cx=\"" (- title-cx (+ 6 (/ (* 6.0 (count (:model scenario))) 2)))
                         "\" cy=\"" (- title-y 4) "\" r=\"5\" fill=\"" scolor "\" stroke=\"#222\" stroke-width=\"0.8\" />"
                         "<text x=\"" title-cx "\" y=\"" title-y
                         "\" text-anchor=\"middle\" font-family=\"sans-serif\" font-size=\"11\" fill=\"#222\">"
                         (svg-escape (:model scenario)) "</text>")]
                (str edges-svg nodes-svg title-svg)))
            scenarios))
        ;; Legend
        legend-y (- height 12)
        legend-items [[:central "Central capture" "#D4A843"]
                      [:capability "Partner capability" "#4A8C6F"]
                      [:network "Network growth" "#4A6F8C"]
                      [:public "Public spillover" "#7B5EA7"]]
        legend-svg
        (apply str
          (map-indexed
            (fn [i [_ lbl col]]
              (let [lx (+ 20 (* i 210))]
                (str "<rect x=\"" lx "\" y=\"" (- legend-y 9) "\" width=\"12\" height=\"12\""
                     " fill=\"" col "\" fill-opacity=\"0.6\" stroke=\"" col "\" />"
                     "<text x=\"" (+ lx 18) "\" y=\"" legend-y
                     "\" font-family=\"sans-serif\" font-size=\"10\" fill=\"#444\">"
                     (svg-escape lbl) "</text>")))
            legend-items))
        svg (str "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" width "\" height=\"" height
                 "\" viewBox=\"0 0 " width " " height "\">"
                 "<rect width=\"100%\" height=\"100%\" fill=\"#FAFAFA\" />"
                 panels legend-svg
                 "</svg>")]
    (spit file svg)))

^:kindly/hide-code
(write-unified-value-network! scenarios "images/value-network-unified.svg")

^:kindly/hide-code
(kind/md
 "![Unified value-flow network](images/value-network-unified.svg)")

;; ## Reading the prior predictive output
;;
;; The scatter clouds show the joint uncertainty over revenue and local
;; capability formation. The services-first model has a tight revenue
;; distribution (all revenue comes from a few consulting and support
;; engagements) but wide spread on capability formation (because the
;; value-flow weights are uncertain). The software-first model has a wider
;; revenue spread (eight enterprise clients is a high-variance Poisson)
;; but consistently low local capability.
;;
;; The surplus box plots make the downside risk visible. Under the
;; services-first model, 10% of draws produce a surplus below the whisker;
;; the software-first model has higher median surplus but also higher
;; variance. None of this is predictive — the priors are illustrative.
;; The value is structural: the model makes it possible to ask "what
;; happens if we are wrong about volume?" and see the answer as a
;; distribution rather than a single number.
