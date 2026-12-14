# Greenworks

Java 21 and libGDX factory-building prototype.

Double-click **Play.bat** to run the included build. After editing source, double-click **run-game.bat** to build and run with Gradle, or use `./gradlew.bat :app:run` in your IDE terminal.

## Four Java files

- `App.java` opens the desktop window.
- `ui/FactoryGame.java` contains the screen, money, placement, removal, camera, and input.
- `model/Building.java` stores a placed machine's type and grid position.
- `model/BuildingType.java` lists machine names and prices.

Pixel art lives in `app/src/main/resources/art`. Edit these PNGs directly. Nearest-neighbor filtering preserves the pixel edges.

## Controls

Choose a machine, then click an empty tile. Green previews mean you can build, and red previews mean the tile is blocked or the machine is too expensive. Right-click or Escape enters inspect mode. Click a machine, then Remove to recover half its cost. WASD or middle drag pans, the mouse wheel zooms, and Home resets the camera.

The starting budget is $1,200. The map is 16 by 16. Edit these values near the top of `FactoryGame.java`.
