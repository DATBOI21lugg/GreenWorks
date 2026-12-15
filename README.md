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

## Pollution

Placed machines emit continuously in this prototype. Scrubbers remove pollution and air also recovers naturally. The meter shows the current level and the net change per second. Fines are deducted from cash every ten simulation seconds when pollution exceeds 60. Each fine is $25 plus $0.50 per excess point, rounded up to a whole dollar.

All pollution balancing values are together at the top of `app/src/main/java/css490/model/Pollution.java`. Change the emissions for each machine, scrubber cleanup, natural recovery, maximum pollution, air quality limit, fine threshold, interval, and dollar amounts there. `rateFor` assigns each building its effect, `netRate` totals them, and `update` advances the pollution level and returns fines. `FactoryGame.java` displays the results and deducts fines from cash.

## Pollution upgrades

Enter Inspect mode and select a placed machine, then click **Upgrade**. Each machine can be upgraded once. The inspector shows its current rate, the upgraded rate, the cost, and whether it is fully upgraded. Upgraded machines have a gold square on the map. Removing a machine refunds half its build and upgrade investment, rounded down.

Edit `app/src/main/java/css490/model/BuildingType.java` to change upgrade costs and effects. Each row gives the name, build price, upgrade price, and upgraded pollution multiplier. For example, `RECYCLER("Recycler", 150, 113, 0.50)` costs $113 to upgrade and produces half its base pollution afterward. A multiplier of `0.25` means 75% less pollution. The scrubber's `1.50` multiplier means 50% more cleanup. These values apply to each upgraded machine individually. Base emissions and cleanup rates are in `Pollution.java`.

Use **run-game.bat** to compile after editing these settings.

## Production and selling

Recyclers make recycled metal every 3 seconds ($10 each), smelters make steel ingots every 5 seconds ($20 each), pulpers make pulp every 4 seconds ($12 each), and paper mills make paper every 6 seconds ($25 each). Production starts automatically after placement. Air scrubbers clean pollution. Machines run independently, and output goes into a shared inventory. Selling all stored units of a product adds their total value to cash. Stored output stays in inventory when a machine is removed.

Edit the product names, `productionSeconds`, and `sellPrice` values in `BuildingType.java` to balance production. One cycle makes one unit. `Building.produce` tracks each machine's timer, and `FactoryGame.updateProduction` collects its output. `sellProduct` handles the sale. Pollution upgrades continue to improve air quality.
