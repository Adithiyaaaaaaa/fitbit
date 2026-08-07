# FreeFit Premium Design System

**Version:** 1.0  
**Design Philosophy:** "Exclusivity, Strength, and Precision."  
**Visual Style:** High-contrast, minimalist, Material 3 based.

---

## 1. Color Palette (Design Tokens)

The palette is designed for a "Luxury Fitness" aesthetic, using a deep Obsidian base with Metallic Gold and Ruby Red accents.

### 1.1 Dark Theme (Primary)
*   **Surface (Obsidian):** `#0F0F0F` (Main background)
*   **Surface Variant:** `#1A1A1A` (Cards, Bottom Sheets)
*   **Primary (Gold):** `#D4AF37` (Action buttons, active states)
*   **On-Primary:** `#000000`
*   **Secondary (Silver):** `#E0E0E0` (Sub-headers, secondary icons)
*   **Tertiary (Ruby):** `#E0115F` (Heart rate, high-intensity alerts)
*   **Outline:** `#333333` (Dividers, borders)
*   **Error:** `#CF6679`

### 1.2 Light Theme
*   **Surface:** `#FAFAFA`
*   **Surface Variant:** `#FFFFFF`
*   **Primary (Gold):** `#AF8F2C`
*   **On-Primary:** `#FFFFFF`
*   **Text (High Emphasis):** `#121212`
*   **Text (Medium Emphasis):** `#666666`

---

## 2. Typography

**Primary Typeface:** *Inter* or *Montserrat* (Clean, geometric, modern).

*   **Display Large:** 57sp / Bold (Dashboard headers)
*   **Headline Medium:** 28sp / Semi-Bold (Section titles)
*   **Title Large:** 22sp / Medium (Card titles)
*   **Body Large:** 16sp / Regular (Default text)
*   **Label Small:** 11sp / All-caps (Overlines, meta-data)

---

## 3. Spacing System (8dp Grid)

*   **Nano:** 4dp
*   **Small:** 8dp (Inner card padding)
*   **Medium:** 16dp (Standard margin, gutter)
*   **Large:** 24dp (Section spacing)
*   **Huge:** 32dp+ (Top-level screen margins)

---

## 4. Components (Material 3)

### 4.1 Buttons
*   **Primary FAB:** Large circular Gold button, Elevation 3, Black icon.
*   **Filled Button:** Fully rounded (stadium shape), Gold background, bold text.
*   **Outlined Button:** 1dp Silver border, transparent background, for secondary actions.
*   **Text Button:** Gold text, no border, used for "See All" or "Cancel".

### 4.2 Cards
*   **Style:** Minimal elevation (Elevation 1), 16dp corner radius.
*   **Workout Card:** Background image with a 60% black gradient overlay. Stats (Duration, Calories) at the bottom.
*   **Nutrition Card:** Clean white/grey surface with progress rings for Macros.

### 4.3 Navigation Bar
*   **Bottom Navigation:** Transparent/Blur background (Glassmorphism), Gold indicator for selected tab, Silver for inactive.
*   **Top App Bar:** Center-aligned title, Obsidian background, Silver icons.

### 4.4 Charts & Data Viz
*   **Weight Chart:** Area chart with Gold gradient fill, Silver grid lines, No-point markers for a sleek look.
*   **Macro Rings:** Thickness 8dp. Protein (Gold), Carbs (Silver), Fats (Ruby).

---

## 5. Visual States

### 5.1 Loading States
*   **Shimmer:** Subtle `#1A1A1A` to `#252525` pulse on cards.
*   **Progress:** Circular Gold indeterminate spinner (2dp stroke).

### 5.2 Empty States
*   **Illustration:** Outline-style icons in Silver.
*   **Copy:** Centralized text: "The journey hasn't started yet. Log your first workout."

### 5.3 Error States
*   **Toast:** Dark grey with a subtle Ruby left-border.
*   **Field Error:** Ruby outline around text fields with 12sp helper text below.

### 5.4 Success States
*   **Checkmark:** Animated "Draw" effect in Gold.
*   **Haptic Feedback:** Short, sharp vibration (20ms).

---

## 6. Icons & Imagery

*   **Icon Style:** Two-tone or Outlined (Material Symbols Rounded). 
*   **Stroke Weight:** 1.5px (Precision look).
*   **Images:** High-contrast, monochromatic or desaturated photography for exercises. Professional, bright photography for recipes.

---

## 7. Animations (Motion)

*   **Standard Easing:** `CubicBezier(0.4, 0.0, 0.2, 1)`
*   **Enter Transition:** Slide-up and Fade-in (250ms).
*   **Exit Transition:** Fade-out (200ms).
*   **Shared Element:** Used for Exercise Image -> Exercise Detail transition to feel "Premium".

---

## 8. Bottom Sheets & Dialogs

*   **Bottom Sheet:** 24dp top-corner radius, "Drag handle" at the top center. Used for logging water/weight.
*   **Dialogs:** Modal with a blurred background (Scrim color `#000000CC`). No border, high-contrast text.

---

## 9. Design Tokens (Summary Table)

| Token Name | Value (Dark) | Usage |
| :--- | :--- | :--- |
| `color-primary` | `#D4AF37` | Main brand color |
| `color-surface` | `#0F0F0F` | Screen background |
| `shape-card` | `16dp` | Corner radius for cards |
| `spacing-main` | `16dp` | Horizontal screen margins |
| `font-main` | `Inter` | Primary typeface |
| `elevation-card` | `1dp` | Shadow for UI elements |
