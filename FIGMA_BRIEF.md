# Figma AI Design Brief — Sky Pirate

---

## 1. Art Style & Color Palette

Sky Pirate uses a **painterly adventure aesthetic** — bold silhouettes, volumetric clouds, and dramatic storm lighting inspired by golden-age nautical illustration. Environments feel expansive and atmospheric, with a strong sense of altitude and danger. Character and environment design leans into stylized realism: detailed enough to read at glance speed during gameplay, loose enough to feel hand-crafted rather than clinical. Color temperature shifts per zone — warm amber for Trade Winds, electric teal-violet for Tempest Belt, cold steel-grey-gold for Sky Fortress.

**Primary Palette:**
- `#1A0A2E` — Deep Void Purple (sky base, night zenith)
- `#C8460A` — Cannon Orange (fire, danger, energy)
- `#E8C44A` — Doubloon Gold (treasure, UI chrome, hero highlights)
- `#2B6B8A` — Storm Teal (mid-sky, water-light, calm zone base)

**Accent Colors:**
- `#F5F0DC` — Parchment Cream (UI text surfaces, panel fill)
- `#7B2FBE` — Tempest Violet (lightning, storm zone glow, enemy emphasis)

**Font Mood:** Weathered bold serif with pirate-era character — think ink-stamped broadsheet headings and worn treasure-map annotations. Numerals must be wide and legible at small sizes (scores, countdowns). Secondary UI uses a clean condensed grotesque so readability is never sacrificed for theme.

---

## 2. App Icon — icon_512.png (512×512px)

**Background:** Deep radial gradient from `#1A0A2E` at corners expanding to `#2B6B8A` behind the central subject, with subtle storm-cloud wisps rendered in dark blue-grey at the lower third — conveying open sky and altitude without filling the frame.

**Central Symbol:** A stylized flying galleon seen from a three-quarter front-low angle, sails full and tattered at the edges, hull plating etched with rivets. The ship angles upward-right, conveying forward momentum. Mast pennants stream behind in warm amber. Scale fills roughly 65% of canvas height.

**Glow & Shadow:** A warm `#E8C44A` rim-light halos the hull underside as if catching sunrise through clouds. A soft `#C8460A` cannon-flash glow pulses from one porthole on the port side. Drop shadow beneath the ship in `#0D0520` at 40% opacity grounds it against the gradient sky.

**Mood:** Daring, adventure-forward, slightly ominous. Instantly readable as "flying pirate ship" at 60px thumbnail.

---

## 3. UI Screens (854×480 landscape)

---

### MainMenuScreen

**A) BACKGROUND IMAGE**

A sweeping panoramic sky at golden hour — the horizon glows amber-orange fading upward through warm teal into deep indigo at top. A fleet of distant airships hangs in silhouette across the mid-horizon, very small, establishing scale. In the foreground left, a massive cloud formation in cream and gold catches the low sun. A decorative **empty horizontal banner shape** — aged parchment texture, rope-tied ends, slightly angled — occupies the upper-center zone (roughly y=60–130px), styled but holding no text or graphics. A second smaller empty banner scroll sits in the lower-center (y=370–430px), curled at corners. Hex dominant: `#1A0A2E`, `#C8460A`, `#E8C44A`, `#2B6B8A`.

**B) BUTTON LAYOUT**
```
PLAY          | top-Y=195px | x=centered          | size=260x60
SHIPYARD      | top-Y=270px | x=centered          | size=260x52
LEADERBOARD   | top-Y=335px | x=centered          | size=260x52
SETTINGS      | top-Y=440px | x=right@20px        | size=120x36
```

---

### ShipyardScreen

**A) BACKGROUND IMAGE**

A floating dry-dock platform anchored in calm Trade Winds sky — pale amber clouds below, open teal sky above. Thick wooden scaffolding frames the left and right edges, with hanging lanterns on chains (unlit, decorative). The platform surface is warm planked wood with iron bolts. Three large **empty rectangular card frames** with rounded corners and rope-border decoration are arranged horizontally across the mid-screen (y=120–320px, evenly spaced), representing ship upgrade slots — interiors completely blank, frames styled with riveted-corner motifs. A horizontal **empty banner** anchors the top (y=20–70px). Subdued depth haze in `#2B6B8A` behind the scaffolding.

**B) BUTTON LAYOUT**
```
UPGRADE [SLOT 1]  | top-Y=330px | x=left@90px         | size=220x48
UPGRADE [SLOT 2]  | top-Y=330px | x=centered          | size=220x48
UPGRADE [SLOT 3]  | top-Y=330px | x=right@90px        | size=220x48
BACK              | top-Y=20px  | x=left@20px         | size=120x44
DOUBLOONS [HUD]   | top-Y=20px  | x=right@20px        | size=180x44
```

---

### GameScreen

**A) BACKGROUND IMAGE**

Active Trade Winds zone sky: a layered parallax-ready background — deep indigo zenith, mid-sky in warm teal, lower third in amber cloud-bank. Volumetric cloud columns rise from bottom in cream-white with gold-lit edges. Three altitude bands are subtly suggested by color temperature: warm at bottom, cool blue in middle, golden-haze near top. The scene is purely atmospheric, no objects, no UI shapes — raw sky art for the scrolling game world. Hex colors: `#1A0A2E` top-bar strip (where HUD will live), `#2B6B8A` mid, `#C8460A` distant cloud-light flares.

**B) BUTTON LAYOUT**
```
PAUSE             | top-Y=10px  | x=right@10px        | size=60x60
DOUBLOONS [score] | top-Y=10px  | x=left@10px         | size=160x44
ALTITUDE [bar]    | top-Y=10px  | x=centered          | size=240x24
```

---

### ZoneBannerScreen

**A) BACKGROUND IMAGE**

Full-screen cinematic sky transition overlay — the background dims to a dark vignette (`#0D0520` at 70% alpha) with dramatic light-ray streaks emanating from center, colored to match the incoming zone: amber-gold for Trade Winds, teal-electric for Tempest Belt, cold silver-blue for Sky Fortress. A large **empty ornate oval frame** — wrought iron or carved wood styled per zone — is centered in the frame (approx 600x200px, y=140–280px), completely blank interior, ready for zone name text drawn by engine. Lightning or cloud-wisp particle effects suggested in background art only. No additional interactive shapes.

**B) BUTTON LAYOUT**
```
[Zone name label]  | top-Y=170px | x=centered         | size=500x100
[Zone subtitle]    | top-Y=285px | x=centered         | size=400x44
CONTINUE           | top-Y=360px | x=centered         | size=220x52
```

---

### BattleScreen

**A) BACKGROUND IMAGE**

Tempest Belt zone: stormy dark sky with towering cumulonimbus in deep violet-grey (`#7B2FBE` tinted). Lightning traces arc across the upper third — white-hot bolts with violet halos, branching naturally. The cloud base roils with textured turbulence. Rain streaks are suggested via diagonal motion-blur lines in very dark teal, semi-transparent. A **fortified stone wall section** runs along the top edge of the frame (y=0–80px) — cannon-embrasure silhouettes cut into it, empty, decorative, no cannons drawn. A matching wall section runs along the bottom (y=400–480px). These wall strips serve as visual anchor for enemy cannon positions drawn by engine. Mid-sky is open combat space, purely atmospheric.

**B) BUTTON LAYOUT**
```
PAUSE             | top-Y=10px  | x=right@10px        | size=60x60
HEALTH [bar]      | top-Y=88px  | x=left@10px         | size=200x24
DOUBLOONS         | top-Y=10px  | x=left@10px         | size=160x44
```

---

### GameOverScreen

**A) BACKGROUND IMAGE**

A smoldering wreckage scene in the sky — dark ash-clouds fill the mid-frame, lit from below by a dying amber-red fire glow (`#C8460A` → `#1A0A2E` gradient top). Burning ember particles drift upward as subtle texture. The scene is melancholy but not graphic — conveys defeat, calls for retry. A large **empty aged-parchment scroll** dominates center (approx 560x260px, y=100–360px) with dramatic tears at the lower edge and a wax-seal impression at bottom center — completely blank interior. Rope-frame border in dark brown. The scroll's empty body is where the engine renders score and stats.

**B) BUTTON LAYOUT**
```
RETRY             | top-Y=375px | x=centered          | size=240x56
MAIN MENU         | top-Y=375px | x=right@120px       | size=200x56
SHARE             | top-Y=375px | x=left@120px        | size=200x56
```

---

### TreasureScreen

**A) BACKGROUND IMAGE**

Celebratory golden sky — the Trade Winds zone in brilliant late-afternoon light, clouds edged in pure gold and white. Light rays burst from the upper center like a treasure-room reveal. Scattered decorative doubloon-coin shapes (flat, stylized, no faces or text) float loosely in the background as ambient decoration — very subtle, not interactive-looking. A wide **empty treasure chest lid frame** occupies the lower center of screen (y=280–440px, 480px wide) — ornate carved wood with iron bands, open-lid silhouette, interior completely blank — engine will animate and fill coins. A **horizontal empty banner** runs across the top (y=10–70px) for "TREASURE COLLECTED" header drawn by engine.

**B) BUTTON LAYOUT**
```
CLAIM             | top-Y=390px | x=centered          | size=260x60
DOUBLE [ad]       | top-Y=390px | x=right@30px        | size=200x60
CONTINUE          | top-Y=450px | x=centered          | size=200x44
```

---

### LeaderboardScreen

**A) BACKGROUND IMAGE**

A grand sky-admiral's map table viewed from above-and-front, set in an open-air crow's nest platform. The background sky is deep evening indigo, stars beginning to emerge at the top corners. The table surface is antique parchment-colored wood with star charts etched in ink — decorative only, no readable text. Five **empty horizontal rank-row panels** are stacked vertically (y=90–390px, each ~55px tall, full width with 40px side margins), styled as worn wooden placards with riveted metal ends — interiors completely blank, engine fills rank, name, score. A top banner frame (y=10–80px) is empty and ready for "TOP PIRATES" header.

**B) BUTTON LAYOUT**
```
BACK              | top-Y=20px  | x=left@20px         | size=120x44
MY RANK           | top-Y=400px | x=centered          | size=300x52
PLAY AGAIN        | top-Y=440px | x=right@20px        | size=200x36
```

---

### SettingsScreen

**A) BACKGROUND IMAGE**

A ship's captain's quarters interior — curved wooden walls with porthole windows showing calm Trade Winds sky outside (`#2B6B8A` tones). Warm lantern-light fills the room from the lower corners in amber. Navigational instruments sit decoratively in the far background (compass, sextant — very small, blurred, never interactive). Three **empty rectangular toggle-panel frames** are arranged vertically in the center of screen (y=90–370px, each approx 540×72px, centered), styled as brass-trimmed instrument panels with engraved borders — interiors completely blank for engine-drawn toggle rows (sound, music, vibration). A small **empty panel frame** sits in the lower right (y=380–445px) for reset/credits. Top banner empty (y=10–75px).

**B) BUTTON LAYOUT**
```
BACK              | top-Y=20px  | x=left@20px         | size=120x44
SOUND [toggle]    | top-Y=108px | x=centered          | size=540x60
MUSIC [toggle]    | top-Y=185px | x=centered          | size=540x60
VIBRATION [toggle]| top-Y=262px | x=centered          | size=540x60
RATE APP          | top-Y=340px | x=centered          | size=260x52
RESTORE PURCHASES | top-Y=400px | x=centered          | size=300x44
```

---

## 4. Export Checklist

- icon_512.png (512×512)
- ui/main_menu_screen.png (854×480)
- ui/shipyard_screen.png (854×480)
- ui/game_screen.png (854×480)
- ui/zone_banner_screen.png (854×480)
- ui/battle_screen.png (854×480)
- ui/game_over_screen.png (854×480)
- ui/treasure_screen.png (854×480)
- ui/leaderboard_screen.png (854×480)
- ui/settings_screen.png (854×480)