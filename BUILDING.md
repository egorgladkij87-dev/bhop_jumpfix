# Building BHop 1.0.18

This source targets Paper 26.3 stable and Java 25.

## GitHub Actions

Push the repository to GitHub. The workflow at `.github/workflows/build.yml` builds the plugin and runs the movement tests. Download `BHop-1.0.18.jar` from the successful Actions run under **Artifacts**.

## Local Gradle build

With JDK 25 and Gradle 9.9.4 installed, run:

```bash
gradle clean build
```

The JAR is written to `build/libs/BHop-1.0.18.jar`.

## Optional integrations

Residence and Towny remain optional (`softdepend`). Their APIs are accessed reflectively, so the project compiles without downloading either plugin API. If Residence is installed, BHop registers and checks its `bhop` flag at runtime.

## Movement settings

- `maximum-speed`: reference speed for the HUD and normal movement, in blocks/second. It is not a hard cap on accumulated horizontal momentum.
- `air-wish-speed`: Source-style limit for the requested air movement direction, in blocks/second.
- `air-acceleration`: air-acceleration coefficient per second. The server tick duration is applied by the plugin.
- `landing-window-ticks`: how long the movement chain may remain active after landing.

W/S/A/D plus mouse yaw define the wish direction. The plugin no longer rotates momentum toward the player's facing automatically and no longer snaps every chained jump to `maximum-speed`. A/D and mouse movement now change the velocity vector through projection-limited air acceleration.

## 1.0.18 jump fix

Normal vertical movement is now handled entirely by Minecraft. BHop changes only horizontal velocity while the player is airborne. This avoids applying a second gravity step on top of vanilla gravity, which made jumps unusually low and short. Custom vertical velocity remains limited to the separate step-up and wall-assist code paths.

### Gradle 9 empty test discovery

`MomentumTest` is a plain Java main-class self-test invoked by the `momentumTest` task, not a JUnit test. The Gradle `test` task is configured with `failOnNoDiscoveredTests = false`; `check` still runs `momentumTest`.
