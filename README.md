# Last Prayer

A RuneLite plugin that marks the protection prayer you last had active in the prayer book.

When you toggle off a protection prayer (Protect from Melee, Protect from Missiles, or Protect from Magic) — either by clicking it off or by switching to another one — an indicator appears around that prayer's icon in the prayer book. The indicator always marks the most recently deactivated protection prayer, so you can quickly see what you were last praying.

The indicator only shows when no protection prayer is currently active. Prayer tracking is tick-accurate: a prayer flicked on and off within a single game tick (0.6s) is not recorded, matching actual game behavior.

## Configuration

- **Indicator style** — how the last used protection prayer is marked:
  - **Outline** — full box around the icon (default)
  - **Underline** — line along the bottom edge
  - **Corners** — bracket marks in the four corners
  - **Fill** — translucent color wash over the icon
  - **Dot** — small dot at the icon's bottom-right
  - **Arrow** — small triangle pointing down at the icon's top
- **Indicator color** — color of the indicator (supports transparency)
- **Line width** — thickness of indicator lines in pixels (outline, underline, and corners styles)
- **Timeout (seconds)** — hides the indicator after this many seconds of no prayer activity. 0 = never timeout.
