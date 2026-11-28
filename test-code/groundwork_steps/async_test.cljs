(ns groundwork-steps.async-test
  "Steps on ClojureScript: a step may return a promise of its context, the
   ones after it wait for it; a step that returns its context runs straight on."
  (:require [cljs.test :refer [async deftest is]]
            [groundwork-steps.api :as steps]))

(def ^:private add-a {:name :a :enter #(assoc % :a 1)})
(def ^:private answer {:name :answer :enter #(steps/add-answer-to-context % (:a %))})
(def ^:private later-b {:name :b :enter #(js/Promise.resolve (assoc % :b 2))})
(def ^:private never {:name :never :enter (fn [_] (throw (js/Error. "ran after the answer")))})

(deftest steps-that-return-their-context-run-as-before
  (is (= {:a 1 :groundwork-steps/answer 1} (steps/run-steps-until-answered [add-a answer never] {})))
  (is (not (steps/promise? (steps/run-steps-until-answered [add-a] {})))))

(deftest a-step-that-waits-makes-the-result-a-promise
  (async done
    (let [r (steps/run-steps-until-answered [add-a later-b answer never] {})]
      (is (steps/promise? r))
      (.then r (fn [c]
                 (is (= {:a 1 :b 2 :groundwork-steps/answer 1} c) "the steps after it saw its context; none after the answer")
                 (done))))))

(deftest a-failed-step-fails-the-promise
  (async done
    (-> (steps/run-steps-until-answered [{:name :bad :enter (fn [_] (js/Promise.reject (js/Error. "db down")))} answer] {})
        (.then (fn [_] (is false "it should fail") (done))
               (fn [e] (is (= "db down" (.-message e))) (done))))))

(deftest then-calls-now-or-later
  (is (= 2 (steps/then 1 inc)))
  (async done
    (.then (steps/then (js/Promise.resolve 1) inc) (fn [v] (is (= 2 v)) (done)))))
