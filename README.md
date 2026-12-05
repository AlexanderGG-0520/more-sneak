# More Sneak

Experimental VALORANT-inspired air crouching for Minecraft 1.20.1 (Fabric).

## Behavior

- Grounded sneak / release: vanilla.
- Airborne standing → crouching: raise the feet by the difference in pose heights (normally 0.3 blocks).
- Airborne crouching → standing: extend the feet downward as far as collision permits. If the full standing box cannot fit, defer to vanilla pose handling.
- Swimming, climbing, elytra, creative flight, spectators, riding and other special movement states are excluded.
- Normal velocity and jump strength are not changed. The camera uses vanilla eye-height interpolation.
- Install the same mod on both the client and server (including singleplayer's integrated server). Vanilla-only peers are not supported by this prototype.

## Build

Use JDK 17 and Gradle 8.6.

```sh
gradle build
```

The remapped JAR is under `build/libs/`. Use `gradle runClient` for local development.

## Manual validation checklist (not yet executed)

- Ground sneak and release on flat ground, slabs, and edges.
- In a jump, press/release sneak at the apex; inspect F3+B hitboxes and F3 coordinates.
- Compare a normal jump against an air crouch jump onto a 1.5-block ledge.
- Release above a platform, underneath a low ceiling, and while intersecting the side of a ledge.
- Hold sneak while jumping, and release after walking off an edge.
- Rapidly toggle in open air; verify no net upward displacement from toggles alone.
- Test falling, fall damage, swimming, ladders, flight, riding and respawn.
- Test on a dedicated server with two modded clients, including latency and position corrections.

This is an initial implementation, not a validated release.
