A short guide to three newer VSAT features: **2D stories** (flat photos instead of 360° photospheres), the **Remote** (control a story from a phone or a second screen), and **anthologies** (curated sets of stories shown in the [VSATLATARIUM](VSATLATARIUM)).

Paths below are relative to your VSAT site, e.g. `/author/story/` means that path on whichever VSAT server you use.

> **Which version?** This page describes the current development code. The production release is older: it has anthologies, but calls them **pilots** (at `/author/pilot`), with no edit or delete buttons, and it does not have 2D stories or the Remote yet. See [Anthologies on the current release](#anthologies-on-the-current-release) below.

---

## 1. 2D stories: no 360° camera needed

A story can show each page's photo either as a **360° photosphere** you look around in, or as a **flat 2D photo** with the text panel floating over it. 2D needs no special camera and no WebGL, so it works on any phone or laptop.

**The author chooses the mode. Readers don't switch.**

- **Your default for new stories.** On **My stories** (`/author/story/`), set **New stories use** to *360° photos* or *Flat photos (2D)*. Choose 2D if you don't have a 360° camera.
- **A whole story.** In the story editor, the **Mode** button in the header toggles the story between 360° and 2D.
- **A single scene.** Each scene header has **Story (…) / 360° / 2D**. *Story* follows the story's mode, and the other two pin that scene. A story can mix 360° and 2D scenes, and the viewer switches between them as the reader follows links.
- **Automatic pinning.** If you upload a photo that isn't a 2:1 panorama to a scene that would show in 360°, that scene is pinned to 2D, because an ordinary photo can't be wrapped into a sphere. Scenes you've pinned yourself are left alone.

### Reading a 2D story

Open a published story as usual. The photo fills the screen, and the text panel shows the page's heading, text and links. Link **hotspots** can also sit on the photo itself; tap one to follow it. Each page has its own address (`?scene=…&page=…`), so you can share a link to a specific page, and the browser's Back button steps back through the story.

### Editing in place (2D)

Signed in as the story's author, click **✎** on the text panel to start editing:

- **Click the photo** to place a link hotspot, then choose which scene it **goes to** and click **Place**.
- **Click the heading or text** to edit it where it stands.
- **Drag the panel** by its header to move it to a new spot on the photo.

Your changes are saved to the story and republished straight away.

---

## 2. The Remote: drive a story from a phone

Use the Remote when one person is reading or presenting, e.g. with a headset or on a projector, and someone else wants to turn the pages from a phone or laptop.

1. Open the story on the main screen (360° or 2D). A badge in the top-right corner shows a short code, e.g. **Remote: K7QM ↗**.
2. On the phone, go to **`/remote`**, type the code under **Join by code**, and tap **Join**. (Clicking the badge on the main screen opens the remote in a new tab instead.)
3. The remote shows the current story, scene and page, a **Go to** list of the page's links, and **⟲ Back to start**. Tap a link and the main screen follows.
4. When the main screen is showing a 360° photosphere, the remote also shows a small picture of it, with a marker for where the viewer is looking and the text they can see.

Stewards who open `/remote` without a code see a lobby of all live sessions. They can tap one to join it, or scan its QR code with a phone. Everyone else needs the code from the badge.

---

## 3. Anthologies: curated sets of stories

An **anthology** is a set of stories grouped around a question, for example a student cohort or a partner project. The VSATLATARIUM (`/story/vsatlatarium`) shows one anthology at a time. Visitors pick one from the **Anthology** chips, and the anthology's question appears underneath.

Only **stewards** can create and edit anthologies.

### Create one

1. Go to **`/author/anthology`**. The VSATLATARIUM also links there through **Manage anthologies →** or **Create an anthology →**.
2. Under **Create an anthology**, fill in:
   - **Title** (at least 3 characters), e.g. "Spring 2026 cohort"
   - **Question**, which frames the collection, e.g. "How do this year's stories picture the city?"
   - **Partner** (optional)
   - **Status**: *Draft*, *Active* or *Complete*

   Then click **Create anthology**.
3. Click **Open** next to it.

### Choose its stories

On the anthology's page, under **Stories**, drag story cards from **Available stories** into **In this anthology** (or back out to remove them). Changes save automatically.

### Notes, edits and deletion

- **Add interpretive note:** pick a story, write a note, and click **Add note**. The notes are listed below the form.
- **Edit** (next to **Details**) changes the title, question, partner or status. Click **Save changes** when you're done.
- **Delete anthology** removes the anthology and its notes. The stories themselves are not affected.
- **View JSON report** gives a machine-readable summary of the anthology.

### Good to know

- **Every anthology is public as soon as it's created, whatever its status.** The VSATLATARIUM lists all of them, newest first, and opens the newest by default. Status is a label for now, not a visibility setting.
- Only published stories can be added.

### Anthologies on the current release

On the production release, anthologies are still called **pilots**:

- The page is **`/author/pilot`**. It isn't linked from the menus, and **any signed-in user** can create pilots, not only stewards.
- Stories are added one at a time with **Add a story…** and **Add**, instead of by dragging.
- **There is no edit or delete button.** Please don't create test pilots there: anything you create is public straight away and can only be removed by a developer. Ask us if you need one changed or removed.

These limits go away when the newer code is deployed.
