# Briefing: Why a VSATELIER?

## 1. The VSATLATARIUM's Limitation

The VSATLATARIUM makes the interpretive layer visible. You can stand inside a dome of stories, see coloured arcs between them, filter to an anthology, scroll back to a sky-disk overview, and feel the atmosphere shift with a vapor slider. This is genuine progress: connections that were hidden as metadata become inhabitable space.

But visibility is not action. A facilitator can point at a dense cluster of causal links and say "look at this pattern" — but then what? The pattern has no handle. There is no way to capture the observation, route it to a deliberation, produce a decision, or track whether the decision led anywhere. The constellation is a diagnostic instrument with no treatment pathway.

Seeing is necessary. It is not sufficient.

## 2. The Need for Deliberation

The VSATLAS essay (Section 5) argues that communities need to "coordinate action" based on shared stories. The VSATLATARIUM makes patterns visible. But between visibility and action sits a gap that neither technology fills: the structured practice of collective interpretation, decision-making, and follow-through.

This gap is not a software problem. It is a facilitation problem, a governance problem, and a learning problem. But software can either obstruct or support it. Currently, the VSATLATARIUM obstructs it — not by doing something wrong, but by stopping at perception. A participant who sees a pattern must leave the constellation, open a separate tool, write an email, schedule a meeting. The insight decays in transit.

The VSATELIER is the design layer that closes this gap: patterns for turning what is seen in the constellation into what is done about it.

## 3. From Observation to Agenda

The first step is capture. When a participant notices a pattern — three stories linked by causal arcs, an isolated cluster that should be connected, a contrast link that reveals a policy gap — they need a way to say: "this matters, and we should discuss it."

The [cluster-as-agenda](cluster-as-agenda.flexiarg) pattern provides this. A flag gesture (click, point, command — the specific interaction depends on the projection surface) captures the cluster, its constituent stories and links, and a framing question proposed by the flagger. The flag becomes an agenda item visible to stewards.

This is deliberately lightweight. It does not require the flagger to write a report or propose a solution. It captures *attention*: something was noticed, and the person who noticed it thinks it deserves collective consideration. The constellation carries the evidence; the flag carries the question.

## 4. From Agenda to Decision

An agenda item without a deliberation process is a suggestion box. The [session-as-rehearsal](session-as-rehearsal.flexiarg) pattern addresses this by treating each facilitated session as a structured pass through the full cycle: explore the constellation, review flagged patterns, discuss, decide, record.

Early sessions should be rehearsals — small anthologies, low-stakes questions, explicit debriefs on the *process* of deliberation rather than just its content. This is because the skills involved (reading spatial patterns, articulating connections, translating observations into proposals, negotiating commitments) are not skills that most participants arrive with. They must be practised.

An atelier, after all, is a workshop: a place where craft is learned through doing. The VSATELIER is named for this: it is where communities learn to deliberate with their own story worlds, not just look at them.

## 5. From Decision to Provenance

When a session produces a decision — fund a programme, change a practice, create a new pilot, connect two previously unlinked stories — that decision should not float free. It should be traceable.

The [decision-provenance](decision-provenance.flexiarg) pattern links each decision record to the agenda flag that prompted it, the stories and arcs that constituted the evidence, the session notes, and the participants who were present. This chain is stored as a first-class object alongside stories and links.

Provenance matters because decisions made from story constellations are not self-evident. A future steward, a new participant, or a sceptical funder can ask: "why did you decide this?" The provenance chain answers: "because stories A, B, and C showed pattern P, which was flagged by participant X, discussed in session Y, and decided by consensus of group Z."

Without provenance, decisions from collective sense-making look like opinions. With provenance, they look like conclusions.

## 6. From Decision to Commitment

A decision that no one owns is a wish. The [annotation-as-commitment](annotation-as-commitment.flexiarg) pattern addresses the gap between "we decided" and "someone did."

Any interpretive note or decision record can be promoted to a commitment: an action item with an owner, a deadline, a success criterion, and a link back to its source. Commitments appear in a steward-visible tracker alongside the constellation.

This promotion is the moment where the interpretive layer stops being a commentary system and becomes a planning tool. The constellation is no longer only a picture of the past — it is a surface for coordinating the future.

The transition from annotation to commitment is also where trust is built or broken. A community that sees its observations systematically translated into owned actions learns to invest in the process. A community that sees observations disappear into minutes learns to stop contributing.

## 7. From Action to Return

The deepest pattern in the VSATELIER is the [return loop](return-loop.flexiarg): outcomes of actions re-enter the constellation as new stories.

A community acts on a pattern surfaced by the constellation. Something happens — a programme runs, a policy changes, a resource is allocated. That outcome is itself a story: what changed, what surprised, what remains unresolved. When the outcome story enters the constellation as a new node, with arcs linking it to the decision that prompted it, the loop closes.

The constellation is no longer a snapshot. It is a living record of a community's cycle of seeing, deliberating, acting, and witnessing. Each pass through the cycle deepens the community's understanding of its own situation and its capacity to change it.

This is the sense in which the VSATELIER is not a tool but a practice: the return loop only works if people actually create outcome stories and link them back. Software can scaffold this (templates, prompts, reminders), but the practice is human.

## 8. Why Projection Independence Matters

Everything described above — flags, agendas, decisions, commitments, return loops — is defined in terms of data structures and interaction contracts, not rendering code. This is deliberate.

The [projection-independence](projection-independence.flexiarg) pattern recognises that the VSATLATARIUM is one surface for these deliberation patterns, but not the only one. The same cycle of flag → discuss → decide → commit → return could operate on:

- **A VR dome**: flag by pointing, decisions appear as glowing nodes
- **AR glasses**: flag by gaze, decisions pin to a physical wall
- **A 2D web interface**: flag by click, decisions appear in a sidebar
- **Nelsonian hypertext**: flag by command, decisions appear as typed links in a ZigZag structure
- **A terminal**: flag by command, decisions appear in a text ledger

The deliberation patterns sit above the projection layer. The VSATLATARIUM flexiargs describe how one projection works. The VSATELIER flexiargs describe what must be true across all of them. A future implementation that replaces the A-Frame dome with AR glasses or a terminal interface inherits the full deliberation vocabulary without rewriting it.

This is also how the pattern library outlives the hardware. The Quest 2 is already heavy and dated. The Steam Frame redistributes weight. AR glasses eliminate headsets entirely. Nelsonian hypertext eliminates 3D. The deliberation cycle survives all of these transitions because it was never defined in terms of any of them.

## 9. Why Federation Completes the Picture

A single constellation serves a single community. But many communities face related challenges without knowing it. A migrant story in one installation and a policy story in another may describe the same systemic failure, but neither community sees the connection.

The [federated-cosmoses](federated-cosmoses.flexiarg) pattern addresses this: each installation publishes a summary (story count, cluster structure, link types, anthology list) without exposing raw content. A meta-constellation renders each installation as a single node. Opt-in cross-boundary links allow specific stories to bridge cosmoses when both stewards consent.

Federation preserves sovereignty — each community owns its data and governance — while enabling the emergent patterns that only appear at scale. This is the digital-library equivalent of inter-library loan: you do not merge the libraries; you create a protocol for sharing what each is willing to share.

Federation also connects the VSATELIER to the VSATLAS business case (Section 9 of the VSATLAS essay): open infrastructure with professional interpretation services. Each federated node is an independent installation. The interpretation, facilitation, and capacity-building services that help one community use its constellation effectively can be offered to any node in the federation.

## 10. The Full Trajectory

The VSATELIER is the third layer in a progression:

| Layer | Verb | What it produces | Essay posture |
|---|---|---|---|
| **VSAT** | create | Artifacts — individual 360° stories | (existing platform) |
| **VSATLAS** | connect | Relationships — interpretive links between stories | Prospective — "here is what we need" |
| **VSATLATARIUM** | inhabit | Space — connections made visible and navigable | Retrospective — "here is what we built" |
| **VSATELIER** | deliberate, act | Decisions — collective action grounded in shared evidence | Prospective — "here is what comes next" |

Each layer changes what the participant does:

1. I make a story.
2. I connect my story to yours.
3. I see our connections.
4. We act on what we see, and what happens next becomes part of the world.

The VSATELIER does not require the VSATLATARIUM's specific technology. It requires that *some* projection surface makes the constellation inhabitable and patterns flaggable. The VSATLATARIUM is the first such surface. It will not be the last.

## Conclusion

The VSATELIER is needed because seeing patterns is not the same as acting on them. The VSATLATARIUM makes the story world visible; the VSATELIER makes it consequential.

The deliberation cycle — flag, discuss, decide, commit, return — is a practice, not a feature. Software scaffolds it; people perform it. The patterns described here define the minimal structures that any projection surface must support for that practice to take root: a way to capture attention, a way to trace reasoning, a way to own actions, and a way to close the loop.

An atelier is a workshop where craft is learned through doing. The VSATELIER is where communities learn to read their own constellations, argue about what they mean, decide what to do, and come back to see what changed. The stories stay at the centre. The technology stays underneath. The practice is what grows.