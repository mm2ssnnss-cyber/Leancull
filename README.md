# LeanCull (Fabric, Minecraft 26.3, client only)

**Status: not compiled or run in game yet.** Treat the first build as a test.

## Build
Install JDK 25, then run `./gradlew build` (Windows: `gradlew.bat build`).
The jar is in `build/libs/`. Put it in `mods/` with Fabric API. Mod Menu is optional.

## What it does
- Skips entities and block entities outside a cone around the view (vanilla/Sodium already cull terrain).
- Caps rendered players per chunk column, globally or per server. Order: priority players
  (glowing, under crosshair, shared vehicle, `priorityPlayers` names), then the nearest.
  Priority players are always shown, even above the cap.
- Optionally limits render distance to save RAM. This changes your video setting and does not restore it.

## Verify the hooks if it fails to start
Run `./gradlew genSources`, open the class in your IDE and compare the signature.

| Target | Method | Confidence |
|---|---|---|
| `client.renderer.extract.LevelExtractor` | `extract(DeltaTracker, Camera, float)` | seen in Sodium 26.3 |
| `client.renderer.entity.EntityRenderer` | `shouldRender(Entity, Frustum, double, double, double, float)` | seen in Sodium 26.3 |
| `client.renderer.blockentity.BlockEntityRenderDispatcher` | `tryExtractRenderState(BlockEntity, float, CrumblingOverlay, boolean)` | seen in EntityCulling source |

Less certain (not seen in those sources): `Minecraft#getCurrentServer`, `ServerData.ip`,
`Minecraft#crosshairPickEntity`, `Projectile`'s package. A rename there shows up as a compile error.

## Limits
- Hidden players are only invisible: they can still hit you and be hit. Check server rules.
- Hidden name tags go with hidden players.
- With shader packs, turn culling off if off-screen shadows disappear.
