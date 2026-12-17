# Glow Fix (Fabric 1.21.11)

Replaces Minecraft's vanilla `entity_outline` post-processing shader (which can cause severe black-speckle screen corruption on mobile GL renderers like GL4ES, LTW, and MobileGlues) with a clean, GLES-safe 3D team-colored glow box & tint visible through walls.

## Features
- Completely disables vanilla `canDrawEntityOutlines` & `drawEntityOutlinesFramebuffer` (like NoGlow) so the screen never corrupts.
- Renders a clean, interpolated 3D outline + soft translucent glow fill in each glowing entity's exact team color using Minecraft 1.21.11's native `GizmoDrawing` pipeline.
- Visible through blocks/walls (`ignoreOcclusion()`), zero offscreen FBOs or post-processing shaders.
- Optional keybind in **Controls -> Miscellaneous** (`Cycle Glow Style`) to switch between `Box + Glow Fill`, `Outline Only`, and `Off`.
