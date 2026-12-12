# Chunk Finder — Fabric 1.21.11

The Right Shift key opens/closes one Kuro-inspired dark Visuals panel. All six feature switches are visible together and can be toggled by clicking their cards: Chunk Finder, Block ESP, amethyst geodes, valuable ores, base/activity clues, and utility blocks. Scan radius and sensitivity controls are also visible in the same panel; use the minus/plus areas to adjust them. The old K and J feature hotkeys have been removed.

Important: the client scans only chunks already loaded and sent to the player. It cannot reveal unloaded chunks or server-only data. Base/activity signals are heuristic indicators (containers, beds, doors, workstations, etc.), not proof of a player base or who placed a block. Sensitivity is currently a displayed setting and does not yet change scoring. No anti-cheat bypass, concealment, packet spoofing, or evasion is included. Use only with server approval.

Build with JDK 21 and Gradle installed: `gradle build`. The JAR should appear in `build/libs/`. The GitHub Actions workflow builds this project and uploads the JAR as an artifact.
