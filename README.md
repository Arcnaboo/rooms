# ROOMS

2D platformer battle royale / survival arena prototype built with **LibGDX** and **Box2D**.

## Run

```bash
gradlew.bat lwjgl3:run
```

## Menu

Launch shows a **main menu** with Play / Quit. Click **PLAY** or press **Enter** to start.

## Controls

| Input | Action |
|-------|--------|
| A / D or ← / → | Move |
| Space | Jump |
| W / S or ↑ / ↓ | Climb ladders |
| Mouse | Aim |
| Left click | Shoot |
| Esc | Return to menu (in-game) |
| R | Restart after match ends |

## MVP gameplay

- **7×7 room grid** with varied layouts (arena, vertical, ladder-heavy, narrow)
- **Inward collapse** every ~14s: outer ring warns (red flash), then becomes deadly
- **Custom platformer movement** (not full rigid-body player physics)
- **Hitscan rifle**, health, death
- **5 simple AI bots** that move toward safe rooms, stop to shoot with low accuracy
- **Mario-style camera** with smooth follow and slight mouse offset
- **Stickman graphics** (procedural limbs, walk/jump/ladder poses, aim-driven gun arm)
- **Main menu** before matches

## Architecture

```
core/src/main/java/arc/rooms/
├── GameConfig.java
├── Main.java
├── screens/        Menu + game screens
├── rendering/      Stickman + world drawing
├── rooms/          Room grid, layouts, teleporters
├── physics/        Box2D static world + platformer controller
├── combat/         Health, hitscan weapon
├── collapse/       Ring collapse timing and phases
├── ai/             Bot state machine (MOVE → ATTACK)
├── entity/         Player, bots
└── rendering/      Shapes, camera, HUD
```

## Tuning

Edit `GameConfig.java` for movement feel, collapse speed, bot count, and camera bounds.

## Out of scope (by design)

Multiplayer, matchmaking, cosmetics, progression, accounts, monetization.
