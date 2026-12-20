# Carrie White mod (Fabric + NeoForge, Minecraft 26.3)

## Getting the jars
**Easiest, no install:** push this folder to a GitHub repository. The workflow in `.github/workflows/build.yml` builds both jars on every push. Open the repo's Actions tab, pick the latest run, and download `carriemod-fabric` and `carriemod-neoforge` from Artifacts.

**Locally:** install JDK 25, then see Build below.

## Build
1. Install JDK 25.
2. `./gradlew :fabric:build :neoforge:build` (Windows: `gradlew.bat ...`), or `./gradlew :fabric:runClient` / `:neoforge:runClient`.
   `./gradlew collectJars` builds both and copies the release jars into `build/mod-jars`.

The Gradle wrapper (Gradle 9.6.0) is included, so no local Gradle install is needed.
Jars land in `fabric/build/libs` and `neoforge/build/libs`.

The repository root must be the folder that directly contains `settings.gradle`, `gradlew`, `fabric/`, `neoforge/` and `common/`. A root `build.gradle` is not required by Gradle; the one included only adds the `buildMods`/`collectJars` convenience tasks.

## Layout
`common/` holds all shared code and assets. It is not a Gradle module: `fabric/` and `neoforge/` each compile it directly, so there is no extra mapping layer to fight. The loader modules only contain entrypoints, event forwarding, and networking glue.

Before you build, rename the package `com.example.carriemod` (and `maven_group`) to your own.

## Controls
- **R**: toggle Rage Mode
- **Hold Z**: open the spell wheel, move the mouse, release to select (picking "Rage Mode" toggles it)

## Rage Mode config
`config/carriemod-rage.json`, created on first run. Auto-activation at low health is off by default. Duration 30 s, cooldown 90 s, activation cost 25. Multipliers: range 1.5, duration 1.5, capacity 2.0, energy efficiency 1.5. While enraged, `skinOnRage` shows the Carrie skin with glowing eyes.

## Using Rage in abilities
```java
double radius = RageApi.range(player, Spell.FORCE, 8.0);
int held      = RageApi.capacity(player, Spell.MASS, 5);
int ticks     = RageApi.duration(player, Spell.SHIELD, 200);
float cost    = RageApi.energyCost(player, Spell.FLIGHT, 2.0f);
```
Outside Rage these return the input unchanged. When the psychic energy system exists, plug it in with `PsychicEnergy.setProvider(...)`; until then Rage's activation cost is free.

## Placeholders
- Spell wheel icons are generated letter badges. Replace the PNGs in `textures/gui/spell/`.
- The Carrie skin is from Planet Minecraft; check its creator's terms before releasing.

## Not done yet
- Arms-raised pose during the transformation (needs a model hook that changed in 26.x) and screen distortion.
- The powers themselves. The wheel selection is stored in `ClientSpellState` and is not yet sent to the server.
- Flight prediction reads the client's own multipliers; sync them from the server when Flight is built.

## If it doesn't compile
Versions in `gradle.properties` are a combination used by other Minecraft 26.3 projects (Loom 1.17, Fabric API 0.161.0+26.3, NeoForge 26.3.0.6-beta, ModDevGradle 2.0.147); newer ones exist. Already corrected against the 26.x APIs: Fabric's `PayloadTypeRegistry.clientboundPlay()/serverboundPlay()`, NeoForge's `ClientPacketDistributor.sendToServer` and client-side payload handlers via `RegisterClientPayloadHandlersEvent`.

Still not compiled against the real 26.3 jars (best reading of the API): `player.sendOverlayMessage`, `g.blit(RenderPipelines.GUI_TEXTURED, ...)`, `g.centeredText`, the `PlayerSkin` constructor in `AbstractClientPlayerMixin`, and `KeyMapping.Category.register`. NeoForge is assumed to put Sponge Mixin on the compile classpath; if `@Mixin` doesn't resolve, add it as `compileOnly`.
