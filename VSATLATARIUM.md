# Briefing: Why Build the VSATLATARIUM?

## 1. VSATLAS's Limitation

VSATLAS adds relational meaning to VSAT: interpretive links, stewardship, and structured pilots. These are essential. But VSATLAS presents its connections as lists, tables, and metadata — forms that are legible to analysts but do not communicate the *shape* of a story world.

A link table tells you that Story A relates to Story B by theme. It does not show you that A and B are neighbours in a constellation where C is far away and D is connected to everything. It does not let you feel the density of a cluster or the isolation of an outlier.

When connections are only described but never shown, participants must hold the topology in their heads. This works for small collections. It breaks down as the world grows.

## 2. The Need for Spatial Form

People navigate space more fluently than they navigate databases. A room full of objects communicates relationships — proximity, grouping, facing — before anyone reads a label.

The VSATLATARIUM translates the relational structure of VSATLAS into spatial form: a 3D constellation where stories are clusters of scene nodes, links are coloured arcs, and the viewer occupies the centre of a dome. This is not decoration. It is a shift from *knowing about* connections to *seeing* them.

The dome projection ([dome-projection](dome-projection.flexiarg)) equalises distance: every story is the same radius away. No story is "above" or "below" another. Orientation replaces ranking as the primary navigation axis. The viewer rotates the sky, not a hierarchy.

## 3. Why Two Levels of Structure

A single dot per story would show inter-story links but hide what makes each story distinctive. A flat field of scenes would show detail but lose story boundaries. The VSATLATARIUM uses both levels simultaneously ([cluster-as-story](cluster-as-story.flexiarg)):

- **Story level**: clusters positioned on the dome surface by golden-spiral distribution, ensuring even spacing regardless of count.
- **Scene level**: nodes within each cluster arranged by force-directed simulation, so internal narrative structure — opening scenes, branches, dead ends — is visible at a glance.

Narrative arcs (orange, within a story) and interpretive links (coloured by type, between stories) are drawn as curved arcs ([arc-as-typed-relation](arc-as-typed-relation.flexiarg)). The arc's colour, opacity, and curvature encode link type (thematic, causal, adjacency, contrast) and status (accepted, proposed, retired). The interpretive grammar that VSATLAS contributors use when proposing connections becomes visible geometry rather than hidden metadata.

## 4. Why Anthologies Matter

The full constellation serves exploration: what is everything, and how does it connect? But facilitators, exhibitions, and course modules need focus. Showing everything at once overwhelms newcomers and dilutes the questions that a particular session is designed to explore.

The VSATLATARIUM solves this with anthology filtering ([anthology-as-filter](anthology-as-filter.flexiarg)). Each VSATLAS pilot — already a named grouping of stories with a guiding question — doubles as an anthology. A query parameter (`?pilot=N`) reshapes the dome around a focused subset. The spatial layout adapts: fewer stories means a tighter vertical band, keeping the constellation compact and legible.

Filtering is cheaper than forking. The same data, the same infrastructure, the same navigation — just a different lens. A facilitator running a workshop on migration stories sees only the migration anthology. A student exploring classical rhetoric sees only those three texts. The full constellation is one click away.

## 5. Why Immersion Matters (VR as First-Class Navigation)

The planetarium metaphor is more than a visual trick. It maps directly to VR hardware ([embodied-browsing](embodied-browsing.flexiarg)): put on a headset and you are *literally* inside the dome, surrounded by stories.

In this mode, navigation becomes bodily. You look toward a cluster; you point at a node; you press a button to enter the story. Spatial memory replaces text search — you remember that a particular story was "over your left shoulder, near the pink cluster." This is how people navigate real spaces, and it transfers naturally to a story world projected on a sphere.

VR also reveals design problems that desktop conceals. A target that is easy to click with a mouse is impossible to hit with a laser pointer at arm's length. The VSATLATARIUM addresses this with generous invisible hit volumes around nodes and labels, and with controller-button shortcuts (B to return to the planetarium) so the viewer never needs to hunt for a UI widget in 3D space.

The long-term direction is an overlay architecture: when a viewer selects a story in VR, the photosphere loads *within* the planetarium scene rather than navigating to a new page. The constellation stays in memory, and pressing B instantly returns to it. This makes the VR experience feel like exploring a building rather than clicking through a website.

## 6. Why the Continuum Between Inside and Outside

A planetarium puts you inside the world. A graph view puts you outside it. Both are useful; switching between them breaks flow.

The sky-disk continuum ([sky-disk-continuum](sky-disk-continuum.flexiarg)) lets the viewer scroll backward from the dome interior, pulling the camera past the origin until the sphere contracts into a visible disk — the full constellation seen from outside. As the camera retreats, dome-projected arcs smoothly straighten to their natural paths. The transition is a zoom, not a teleport.

This matters for facilitation. A facilitator projecting to a group may want the overview disk; a participant exploring individually may want the immersive dome. They are the same view at different distances.

## 7. Why Affect Is a Parameter

The same constellation that serves analytical review at a workshop also hangs on a gallery wall at an exhibition. These contexts need different atmospheres but identical data.

The vapor slider ([vapor-as-affect](vapor-as-affect.flexiarg)) separates affect from structure. At zero, the view is dark and precise — arcs are thin, the dome is barely visible, and the focus is on topology. At maximum, the dome glows pink, arcs bloom and fatten, particle dust drifts through the volume, and hover halos pulse with light. The data does not change; the emotional register does.

This is not cosmetic. It is a design decision about who the interface is for at a given moment. Vapor low: the analyst. Vapor high: the visitor who does not yet know what they are looking at but can feel that it is alive.

## 8. Why Performance Is a Design Constraint

A 3D scene rendered server-side on every request consumes CPU proportional to the square of the scene count. On a modest host (2 CPUs, 4 GB RAM), an uncached VSATLATARIUM with a few dozen stories can saturate the processor and swap-thrash the machine.

The cached layout computation ([cached-layout-computation](cached-layout-computation.flexiarg)) solves this by fingerprinting the inputs — stories, scenes, links, view mode, anthology — and storing the computed layout in memory. The first request computes; every subsequent request with unchanged data returns instantly. The fingerprint invalidates automatically when stories are added, removed, or relinked.

This is not premature optimisation. It is the difference between a demo that works once and an installation that survives a room full of people refreshing simultaneously.

## 9. This Is One Projection, Not the Only One

Everything described above — the dome, the arcs, the VR controllers, the scroll-back, the vapor slider — is one specific implementation. It is built with A-Frame, Three.js, and WebXR. It runs in a browser. It targets Quest 2 controllers. These are choices, not requirements.

The underlying patterns — that stories cluster, that links have types, that anthologies filter, that zoom moves between immersion and overview, that affect can be separated from structure — are independent of this technology stack. The same patterns could be projected onto:

- **AR glasses**: constellations overlaid on a physical room, stories pinned to walls
- **A 2D force-directed graph**: the geomview already approximates this
- **Nelsonian hypertext**: arcs become typed links in a ZigZag-like structure, navigable by keyboard
- **A terminal interface**: constellation as textual cross-references, navigable by command

The VSATLATARIUM is proof that the patterns work when projected onto 3D/VR. It is not proof that 3D/VR is the only — or even the best — projection. Future implementations may use lighter hardware, simpler renderers, or entirely text-based interfaces. The patterns should survive all of them.

This is the key relationship between the VSATLATARIUM and the VSATELIER (the deliberation layer that sits above it): the VSATELIER patterns ([projection-independence](../vsatelier/projection-independence.flexiarg)) define *what must be true* regardless of rendering surface. The VSATLATARIUM patterns define *how it looks* when the surface is a WebXR dome. Both are necessary; neither is sufficient.

## 10. How This Relates to the VSATLAS Proposition

The VSATLAS wiki page argues that connected story worlds need three layers (story, interpretive, stewardship), that open participation sustains them, and that professional services (facilitation, interpretation, capacity building) are the business model.

The VSATLATARIUM does not replace any of this. It *realises* it in spatial form — one spatial form among several possible:

| VSATLAS concept | VSATLATARIUM realisation | Projection-independent pattern |
|---|---|---|
| Connected story world | Dome projection — the world as a sphere you inhabit | Stories have spatial proximity; the viewer is situated among them |
| Non-destructive relational layers | Typed arcs — coloured, status-modulated, toggleable | Links are visible, typed, and filterable |
| Three-layer architecture | Two-level clustering — stories contain scenes, links bridge stories | Part-whole structure is explicit at two scales |
| Interpretive views | Anthology filtering — pilot-scoped constellations | Curated subsets reshape the view without forking data |
| Facilitation scaffolds | Vapor slider + sky-disk continuum — tune for context | Affect and scale are adjustable parameters |
| Community engagement | Embodied VR browsing — gesture replaces search | Navigation uses the body's native spatial repertoire |
| Proof of concept scope | Cached layout — viable on constrained hardware | Computation scales with the deployment, not the ambition |

The third column is what the VSATELIER inherits. It describes what any projection surface must provide. The second column is how the VSATLATARIUM provides it today.

## 11. What Comes Next

The VSATLATARIUM makes the interpretive layer visible. The VSATELIER ([vsatelier patterns](../vsatelier/)) would make it actionable:

- **Cluster as agenda**: flagging visible patterns for deliberation
- **Decision provenance**: tracing decisions back to the stories that motivated them
- **Annotation as commitment**: promoting observations into accountable actions
- **Return loop**: outcomes re-entering the constellation as new stories
- **Session as rehearsal**: practising the full cycle in low-stakes settings before consequential use
- **Federated cosmoses**: connecting independent constellations across organisations

These patterns complete the arc from VSAT (I make a story) through VSATLAS (I connect my story to yours) and VSATLATARIUM (I see our connections) to VSATELIER (we act on what we see, and what happens next becomes part of the world).

The VSATLATARIUM is one station on this trajectory. It exists. It works. And it is, deliberately, an implementation: a specific projection of patterns that will outlive the particular dome, headset, and framework that render them today.

## Conclusion

The VSATLATARIUM is needed because relational meaning that exists only as metadata does not change how people see a story world. Spatial projection, typed arcs, anthology filtering, continuous zoom, embodied navigation, and affective tuning together make the interpretive layer of VSATLAS into something participants can explore, discuss, and feel.

This is not a visualisation added to a database. It is the moment where a collection of linked stories becomes a world — a place you can stand inside, look around, point at something, and say: *that one, over there, is connected to this one right here, and here is why.*

It is also, explicitly, one rendering of that moment. The patterns it demonstrates — proximity, typed connection, filtered focus, continuous scale, separable affect — are not bound to WebXR or A-Frame or any particular headset. They are the design vocabulary for any surface that wants to make a story world inhabitable. The VSATLATARIUM is the first speaker of that vocabulary. It will not be the last.