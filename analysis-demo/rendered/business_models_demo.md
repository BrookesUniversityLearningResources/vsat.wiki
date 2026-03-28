# VSAT Value Chains Demo

This notebook is a proof-of-concept for a publishing pipeline where we:

- author analysis in Clojure,
- render it through Clay,
- ask Quarto for GitHub Flavored Markdown,
- and publish generated markdown plus assets.

The assumptions live in an external `EDN` file. That keeps inputs,
model, and prose separate, which is important once the scenarios start
carrying more than simple revenue assumptions.

**Assumptions file:** `analysis-demo/assumptions.edn`

Illustrative annual assumptions for comparing service-led, hybrid, and
software-led value mixes.

## Assumptions

| Model | Software clients | Software price | Support clients | Support price | Consulting engagements | Consulting fee |
|----|----|----|----|----|----|----|
| Services-first open platform | 0 | GBP 0 | 4 | GBP 6,000 | 8 | GBP 18,000 |
| Hybrid open core + enterprise | 3 | GBP 22,000 | 4 | GBP 8,000 | 5 | GBP 16,000 |
| Software-first enterprise | 8 | GBP 30,000 | 6 | GBP 10,000 | 2 | GBP 12,000 |

## Cost assumptions

| Model | Fixed operating cost | Software cost / client | Support cost / client | Consulting cost / engagement |
|----|----|----|----|----|
| Services-first open platform | GBP 70,000 | GBP 0 | GBP 2,500 | GBP 9,000 |
| Hybrid open core + enterprise | GBP 90,000 | GBP 7,000 | GBP 3,000 | GBP 8,000 |
| Software-first enterprise | GBP 130,000 | GBP 9,000 | GBP 3,500 | GBP 7,000 |

## Scenario framing

| Model | Interpretation |
|----|----|
| Services-first open platform | Open infrastructure plus paid support, facilitation, and consulting. |
| Hybrid open core + enterprise | Open core plus some enterprise contracts, with services still carrying much of the revenue. |
| Software-first enterprise | Enterprise licensing and support dominate, with consulting as a smaller add-on. |

## Non-financial covariates

| Model | Organisations engaged | Stewards trained | Active facilitators | Sustained installations | Federated links |
|----|----|----|----|----|----|
| Services-first open platform | 8 | 24 | 10 | 6 | 4 |
| Hybrid open core + enterprise | 9 | 18 | 8 | 5 | 3 |
| Software-first enterprise | 11 | 9 | 4 | 3 | 1 |

## Aggregated financial results

| Model | Total revenue | Total cost | Operating surplus | Operating margin | Service share | Revenue per organisation |
|----|----|----|----|----|----|----|
| Services-first open platform | GBP 168,000 | GBP 152,000 | GBP 16,000 | 10% | 100% | GBP 21,000 |
| Hybrid open core + enterprise | GBP 178,000 | GBP 163,000 | GBP 15,000 | 8% | 63% | GBP 19,778 |
| Software-first enterprise | GBP 324,000 | GBP 237,000 | GBP 87,000 | 27% | 26% | GBP 29,455 |

## Derived value dimensions

| Model | Central capture | Local capability formation | Network growth | Public / ecosystem spillover |
|----|----|----|----|----|
| Services-first open platform | 6 | 24 | 4 | 19 |
| Hybrid open core + enterprise | 9 | 18 | 3 | 15 |
| Software-first enterprise | 11 | 9 | 1 | 7 |

## Financial mix plot

![Illustrative annual revenue
mix](images/business-models-revenue-mix.svg)

## Cost mix plot

![Illustrative annual operating cost
mix](images/business-models-cost-mix.svg)

## Revenue, cost, and surplus

![Revenue, cost, and operating
surplus](images/business-models-surplus.svg)

## Tradeoff plot

![Revenue versus local capability
formation](images/business-models-tradeoff.svg)

## Value flow diagrams

### Services-first open platform

![Services-first open platform value
flow](images/value-flow-services-first-open-platform.svg)

### Hybrid open core + enterprise

![Hybrid open core + enterprise value
flow](images/value-flow-hybrid-open-core-enterprise.svg)

### Software-first enterprise

![Software-first enterprise value
flow](images/value-flow-software-first-enterprise.svg)

## Reading the output

This version of the demo is less dependent on a single abstract score.
The explicit `value-flows` make it possible to ask where value is
created, captured, distributed, or allowed to spill over into a wider
network. The diagrams are still illustrative, but they are at least
inspectable and open to revision in a way that a hidden scalar is not.
