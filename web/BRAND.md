# GALAXY MAP — Brand & Web Design Guidelines

## 1. Idea

GALAXY MAP should feel like an established aerospace product company, not a game store or a generic SaaS landing page. The website treats an interstellar navigation app as a real consumer product: precise, quiet, confident, and a little distant.

The visual reference points are editorial product photography, spacecraft documentation, and high-end hardware launch pages. We borrow their discipline, not their layouts.

**Principles**

1. Restraint over spectacle.
2. Space is created by emptiness, not by more effects.
3. Every technical detail has a reason.
4. The app UI is the product proof; the website is the frame.
5. Motion should be observed, not noticed.

## 2. Logo

The signature mark is a **coordinate aperture with a bearing vector**:

- four offset corner brackets define a mapping frame;
- a single diagonal line carries a heading;
- a small solid point marks the current coordinate.

It deliberately avoids the planet-and-ring cliché and works at 16 px as well as in the large footer.

```text
┌     ┐
  \ ·
└     ┘
```

The wordmark is always uppercase **GALAXY MAP**, set in Instrument Sans with 0.14em tracking. Do not rename the product, combine the name with another brand, or place the mark on a colourful gradient.

Minimum sizes: 20 px mark, 12 px wordmark. Clear space must be at least the width of the mark on every side.

## 3. Colour

| Token | Value | Use |
| --- | --- | --- |
| Deep space | `#07090A` | Main page background |
| Elevated black | `#0A0D0F` | Download section, footer |
| Instrument panel | `#0D1113` | Map chrome, spec blocks |
| White ink | `#F0F3F4` | Headlines and primary content |
| Soft ink | `#C4CBCD` | Secondary prose |
| Dim ink | `#8C959A` | Supporting text, labels |
| Faint ink | `#616A6F` | Metadata |
| Structural line | `rgba(233,241,244,0.13)` | 1 px separators and borders |
| Ice accent | `#D4E7EF` | Button fill, selected route, focus |
| Cool accent | `#9AB7C4` | Map marks and small highlights |
| Warning rust | `#B97868` | Risk states only |

No rainbow gradients. No purple/blue glow as a page background. No large colour fields competing with the starfield. The only atmospheric gradients are the hero scrim and the darkness around generated celestial imagery.

## 4. Typography

| Role | Family | Rules |
| --- | --- | --- |
| Display / editorial | Instrument Sans variable | Weight 440–480, tight tracking (−0.05em), uppercase English |
| Body / Chinese | Instrument Sans + PingFang SC / Noto Sans SC | 14–17 px, 1.8 line height, low contrast grey |
| Technical labels | IBM Plex Mono | 7–9 px, 0.08–0.14em tracking, uppercase |

Display sizes use `clamp()` and range from 45 px to 128 px on desktop. Chinese prose is never letter-spaced like display Latin. Metadata is always set in mono.

Do not use more than two type families. Do not use gradient text. Do not set long Chinese paragraphs in uppercase or monospace.

## 5. Layout

- Maximum content width: 1440 px.
- Page gutter: `clamp(20px, 4.5vw, 80px)`.
- Desktop uses a 12-column editorial grid; key text blocks do not fill the viewport.
- Large headings may occupy 7–8 columns; supporting prose sits in a narrower 3–4 column note.
- Section rhythm: 100–180 px desktop, 86 px mobile.
- Thin horizontal rules separate major chapters.
- Avoid stacking every section into a rounded card. Panels are full-width, squared, and bordered only when they represent a real technical object.

## 6. Buttons and links

- Rectangular, 1 px border, 1 px radius maximum.
- Primary action: light ice fill with deep-space text.
- Secondary action: underlined text with a small directional glyph.
- No pill buttons. No floating bubbles. No full-width glow.
- Hover states shift colour and border only; no scaling or bounce.
- Focus ring: 1 px ice outline with 4 px offset.
- Minimum interactive size on mobile: 42 px.

## 7. Imagery

- App screenshots must come from the actual Android project, cropped consistently and compressed to WebP.
- Planet / starfield / black-hole artwork is generated procedurally in `tools/generate_art.py`; no stock imagery or AI-generated generic space art.
- Images are dark, low saturation and directional. Avoid glossy 3D renders, lens flares and neon planets.
- Keep app screenshots inside restrained hardware frames with a maximum 1 px bright edge. Do not add floating 3D perspective or fake reflections.
- Image caption labels use 7–8 px mono text.

## 8. Motion

- Reveal: 0.9 s cubic-bezier(0.18,0.72,0.22,1), 18 px upward movement, once per section.
- Parallax: only the hero planet, maximum ±12 px relative movement.
- Map: slow route marker and star twinkle; it stops when the map is offscreen.
- Interactions: 0.2–0.35 s colour/border transitions.
- Respect `prefers-reduced-motion`. No autoplay video, no flashing, no mouse-follow effects.

## 9. Writing

- English for chapter headings and technical labels.
- Chinese for explanation and product copy.
- Use precise claims. If a feature is a simulation, say so.
- Avoid empty marketing phrases such as “revolutionary”, “unleash”, “next-generation ecosystem”.
- Keep sentences short. Let whitespace carry importance.

## 10. Asset conventions

- Screens: `assets/img/screens/{map,search,detail,route,navigation,event}.webp`.
- Celestial art: `assets/img/{planet,starfield,deep-field,danger-field}.webp`.
- Aspect ratio of app screens: source 1260 × 2660 after trimming system bars.
- Downloadable APK: `downloads/galaxy-map-android.apk`.
- Build metadata is centralised in `assets/js/config.js`.
