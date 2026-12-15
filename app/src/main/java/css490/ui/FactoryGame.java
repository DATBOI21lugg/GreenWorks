package css490.ui;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.*;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import css490.model.*;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The factory building screen and its pollution display. */
public final class FactoryGame extends ApplicationAdapter {
    private static final Color INK = Color.valueOf("e3dfc7"), MUTED = Color.valueOf("a5afa2"),
            GREEN = Color.valueOf("dcbb69"), RED = Color.valueOf("ee9381");
    private static final int GRID_WIDTH = 16;
    private static final int GRID_HEIGHT = 16;
    private final List<Building> buildings = new ArrayList<>();
    private int cash = 1200;
    private final Map<BuildingType, Integer> inventory = new HashMap<>();
    private final Map<BuildingType, Label> inventoryLabels = new HashMap<>();
    private final Map<BuildingType, TextButton> sellButtons = new HashMap<>();
    private final Pollution pollution = new Pollution();
    private String message = "Choose a building to start your factory.";
    private final Map<BuildingType, Texture> machines = new HashMap<>();
    private final Texture[] floorTiles = new Texture[4];
    private Texture hazard;
    private Texture wall;
    private Stage stage;
    private Skin skin;
    private FactoryFloor floor;
    private BuildingType tool;
    private Building selected;
    private Label money;
    private Label details;
    private Label status;
    private TextButton inspectButton;
    private TextButton remove;
    private TextButton upgrade;
    private Label airQuality;
    private Label pollutionDetails;
    private ProgressBar pollutionMeter;
    private final Map<BuildingType, TextButton> buildButtons = new HashMap<>();

    @Override
    public void create() {
        skin = createSkin();
        stage = new Stage(new ScreenViewport());
        loadArt();
        buildInterface();
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override
            public boolean keyDown(int key) {
                if (key == Input.Keys.ESCAPE) {
                    inspect();
                    return true;
                }
                if (key == Input.Keys.HOME) {
                    floor.resetView();
                    return true;
                }
                return false;
            }
        }));
        refresh();
    }

    private void loadArt() {
        for (BuildingType type : BuildingType.values()) {
            machines.put(type, loadTexture(type.name().toLowerCase(Locale.ROOT)));
            inventory.put(type, 0);
        }
        for (int index = 0; index < floorTiles.length; index++) {
            floorTiles[index] = loadTexture("floor" + index);
        }
        hazard = loadTexture("hazard");
        wall = loadTexture("wall");
    }

    private Texture loadTexture(String name) {
        Texture texture = new Texture(Gdx.files.internal("art/" + name + ".png"));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return texture;
    }

    private Building buildingAt(int x, int y) {
        for (Building building : buildings) {
            if (building.x == x && building.y == y) {
                return building;
            }
        }
        return null;
    }

    private String placementProblem(BuildingType type, int x, int y) {
        if (type == null) {
            return "Select a building first.";
        }
        if (x < 0 || y < 0 || x >= GRID_WIDTH || y >= GRID_HEIGHT) {
            return "Choose a tile inside the factory grid.";
        }
        if (buildingAt(x, y) != null) {
            return "That tile is already occupied.";
        }
        if (cash < type.cost) {
            return "You need $" + type.cost + " to build " + type.label + ".";
        }
        return null;
    }

    private boolean canPlace(BuildingType type, int x, int y) {
        return placementProblem(type, x, y) == null;
    }

    private void placeBuilding(BuildingType type, int x, int y) {
        String problem = placementProblem(type, x, y);
        if (problem != null) {
            message = problem;
            return;
        }
        buildings.add(new Building(type, x, y));
        cash -= type.cost;
        message = "Built " + type.label + " for $" + type.cost + ".";
    }

    private void updateProduction(float seconds) {
        for (Building building : buildings) {
            int produced = building.produce(seconds);
            int stored = inventory.get(building.type);
            inventory.put(building.type, stored + produced);
        }
    }

    private void sellProduct(BuildingType type) {
        int amount = inventory.get(type);
        if (amount <= 0) {
            return;
        }
        int income = amount * type.sellPrice;
        cash += income;
        inventory.put(type, 0);
        message = "Sold " + amount + " " + type.productName + " for $" + income + ".";
    }

    private void removeSelectedBuilding() {
        if (selected == null) {
            return;
        }
        buildings.remove(selected);
        cash += selected.refund();
        message = "Removed " + selected.type.label + ". Refunded $" + selected.refund() + ".";
        selected = null;
    }

    private void upgradeSelectedBuilding() {
        if (selected == null) {
            return;
        }
        if (selected.upgraded()) {
            return;
        }
        int cost = selected.type.upgradeCost;
        if (cash < cost) {
            message = "You need $" + cost + " to upgrade " + selected.type.label + ".";
            return;
        }
        if (selected.upgrade()) {
            cash -= cost;
            message = "Upgraded " + selected.type.label + " for $" + cost + ".";
        }
    }

    private void inspect() {
        tool = null;
        selected = null;
    }

    private Skin createSkin() {
        Skin gameSkin = new Skin();
        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE);
        pixel.fill();
        gameSkin.add("white", new Texture(pixel));
        pixel.dispose();
        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        font.setUseIntegerPositions(true);
        gameSkin.add("default-font", font);
        gameSkin.add("default", new Label.LabelStyle(font, INK));
        TextButton.TextButtonStyle buttons = new TextButton.TextButtonStyle();
        buttons.font = font;
        buttons.fontColor = INK;
        buttons.disabledFontColor = Color.valueOf("637d7b");
        buttons.up = drawable(gameSkin, "3d4b4d", 9);
        buttons.over = drawable(gameSkin, "58665c", 9);
        buttons.down = drawable(gameSkin, "515c43", 9);
        buttons.disabled = drawable(gameSkin, "2e383d", 9);
        gameSkin.add("default", buttons);
        ProgressBar.ProgressBarStyle meter = new ProgressBar.ProgressBarStyle();
        meter.background = gameSkin.newDrawable("white", Color.valueOf("192228"));
        meter.knobBefore = gameSkin.newDrawable("white", Color.WHITE);
        ((BaseDrawable) meter.background).setMinHeight(12);
        ((BaseDrawable) meter.knobBefore).setMinHeight(12);
        gameSkin.add("default-horizontal", meter);
        return gameSkin;
    }

    private Drawable drawable(Skin gameSkin, String hex, int padding) {
        String key = "bevel-" + hex;
        if (!gameSkin.has(key, Texture.class)) {
            Pixmap frame = new Pixmap(8, 8, Pixmap.Format.RGBA8888);
            Color fill = Color.valueOf(hex);
            frame.setColor(Color.valueOf("151e24"));
            frame.fill();
            frame.setColor(fill);
            frame.fillRectangle(1, 1, 6, 6);
            frame.setColor(fill.cpy().lerp(Color.valueOf("ced1af"), .25f));
            frame.fillRectangle(1, 1, 6, 1);
            frame.fillRectangle(1, 1, 1, 6);
            Texture texture = new Texture(frame);
            frame.dispose();
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            gameSkin.add(key, texture);
        }
        NinePatchDrawable result = new NinePatchDrawable(new NinePatch(gameSkin.get(key, Texture.class), 2, 2, 2, 2));
        result.setLeftWidth(padding);
        result.setRightWidth(padding);
        result.setTopHeight(padding);
        result.setBottomHeight(padding);
        return result;
    }

    private Table panel(String title) {
        Table table = new Table();
        table.background(drawable(skin, "29353b", 0));
        table.pad(13);
        table.defaults().left().spaceBottom(7);
        if (title != null) {
            table.add(text(title, GREEN)).growX().row();
        }
        return table;
    }

    private Label text(String value, Color color) {
        Label label = new Label(value, skin);
        label.setColor(color);
        return label;
    }

    private Label wrapped(String value, Color color) {
        Label label = text(value, color);
        label.setWrap(true);
        return label;
    }

    private TextButton button(String title) {
        TextButton newButton = new TextButton(title, skin);
        newButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                buttonClicked(newButton);
            }
        });
        return newButton;
    }

    private void buttonClicked(TextButton clickedButton) {
        if (clickedButton == inspectButton) {
            inspect();
            return;
        }
        if (clickedButton == upgrade) {
            upgradeSelectedBuilding();
            return;
        }
        if (clickedButton == remove) {
            removeSelectedBuilding();
            return;
        }
        for (BuildingType type : BuildingType.values()) {
            if (clickedButton == sellButtons.get(type)) {
                sellProduct(type);
                return;
            }
            if (clickedButton == buildButtons.get(type)) {
                tool = type;
                selected = null;
                return;
            }
        }
    }

    private void buildInterface() {
        Table root = new Table();
        root.setFillParent(true);
        root.pad(16);
        root.defaults().space(8);
        stage.addActor(root);

        Table header = panel(null);
        Label title = text("GREENWORKS TYCOON", GREEN);
        title.setFontScale(2f);
        header.add(title).expandX();
        money = text("", GREEN);
        money.setFontScale(1f);
        header.add(money);
        root.add(header).colspan(3).growX().height(60).row();

        Table sidebar = panel("Build");
        sidebar.top();
        sidebar.add(wrapped("Choose a building, then click an empty tile.", MUTED)).growX().row();
        inspectButton = button("Inspect / select");
        sidebar.add(inspectButton).growX().row();
        for (BuildingType type : BuildingType.values()) {
            TextButton build = button(type.label + "  $" + type.cost);
            build.clearChildren();
            build.add(new Image(machines.get(type))).size(32).padRight(8);
            build.add(build.getLabel()).expandX().left();
            buildButtons.put(type, build);
            sidebar.add(build).growX().height(46).row();
        }
        sidebar.add(text("Selection", GREEN)).padTop(12).row();
        details = wrapped("", INK);
        sidebar.add(details).growX().row();
        upgrade = button("Upgrade");
        sidebar.add(upgrade).growX().row();
        remove = button("Remove");
        sidebar.add(remove).growX().row();
        sidebar.add(text("Pollution", GREEN)).padTop(16).row();
        airQuality = text("", INK);
        sidebar.add(airQuality).growX().row();
        pollutionMeter = new ProgressBar(0, (float) Pollution.MAX_POLLUTION, 0.1f, false, skin);
        sidebar.add(pollutionMeter).growX().height(12).row();
        pollutionDetails = wrapped("", MUTED);
        sidebar.add(pollutionDetails).growX().row();
        ScrollPane.ScrollPaneStyle scrollStyle = new ScrollPane.ScrollPaneStyle();
        scrollStyle.vScrollKnob = skin.newDrawable("white", MUTED);
        ((BaseDrawable) scrollStyle.vScrollKnob).setMinWidth(6);
        ((BaseDrawable) scrollStyle.vScrollKnob).setMinHeight(24);
        ScrollPane sidebarScroll = new ScrollPane(sidebar, scrollStyle);
        sidebarScroll.setScrollingDisabled(true, false);
        sidebarScroll.setFadeScrollBars(false);
        root.add(sidebarScroll).width(250).growY();

        floor = new FactoryFloor();
        root.add(floor).grow().minSize(300, 250);
        Table market = createMarket();
        ScrollPane marketScroll = new ScrollPane(market, scrollStyle);
        marketScroll.setScrollingDisabled(true, false);
        marketScroll.setFadeScrollBars(false);
        root.add(marketScroll).width(220).growY().row();
        status = text("", MUTED);
        root.add(status).colspan(3).growX().height(24);
    }

    private Table createMarket() {
        Table market = panel("Inventory and market");
        market.top();
        market.add(wrapped("Machines produce automatically. Sell your stored goods here.", MUTED)).growX().row();
        for (BuildingType type : BuildingType.values()) {
            if (type.productionSeconds > 0) {
                market.add(text(type.productName, GREEN)).growX().padTop(12).row();
                Label stock = wrapped("", INK);
                inventoryLabels.put(type, stock);
                market.add(stock).growX().row();
                TextButton sell = button("Sell all");
                sellButtons.put(type, sell);
                market.add(sell).growX().row();
            }
        }
        return market;
    }

    private void updateInventoryDisplay() {
        for (BuildingType type : BuildingType.values()) {
            if (type.productionSeconds > 0) {
                int amount = inventory.get(type);
                int value = amount * type.sellPrice;
                String text = "Stored: " + amount + " / $" + type.sellPrice + " each";
                text += "\n1 unit every " + type.productionSeconds + " seconds per machine";
                inventoryLabels.get(type).setText(text);
                sellButtons.get(type).setText("Sell all / $" + value);
                sellButtons.get(type).setDisabled(amount == 0);
            }
        }
    }

    @Override
    public void render() {
        float elapsed = Gdx.graphics.getDeltaTime();
        updateProduction(elapsed);
        int fine = pollution.update(elapsed, buildings);
        if (fine > 0) {
            cash -= fine;
            message = "Pollution fine: $" + fine + ". Add scrubbers or remove polluting machines.";
        }
        float delta = Math.min(elapsed, .25f);
        floor.updatePan(delta);
        refresh();
        ScreenUtils.clear(Color.valueOf("192228"));
        stage.act(delta);
        stage.draw();
    }

    private void refresh() {
        money.setText("Cash  $" + cash);
        updateBuildButtons();
        updateMachineDetails();
        updatePollutionDisplay();
        updateInventoryDisplay();
        status.setText(message);
    }

    private void updateBuildButtons() {
        for (BuildingType type : BuildingType.values()) {
            String buttonText = type.label + "  $" + type.cost;
            if (tool == type) {
                buttonText = "> " + buttonText;
            }
            buildButtons.get(type).setText(buttonText);
        }
    }

    private String describePollutionRate(double rate) {
        if (rate < 0) {
            return String.format(Locale.US, "Cleanup: %.2f points/sec", Math.abs(rate));
        }
        return String.format(Locale.US, "Emissions: %.2f points/sec", rate);
    }

    private void updateMachineDetails() {
        upgrade.setDisabled(true);
        upgrade.setText("Select a machine to upgrade");
        remove.setDisabled(selected == null);

        if (tool != null) {
            String text = tool.label + " costs $" + tool.cost + ".";
            text += "\nGreen tiles are valid. Red tiles are blocked.";
            text += "\n" + describePollutionRate(Pollution.rateFor(tool));
            if (tool.productionSeconds > 0) {
                text += "\nProduces 1 " + tool.productName + " every " + tool.productionSeconds + " seconds.";
            }
            details.setText(text);
            return;
        }
        if (selected == null) {
            details.setText("Click a placed building to select it for removal.");
            return;
        }

        BuildingType type = selected.type;
        String text = type.label + " at (" + selected.x + ", " + selected.y + ").";
        text += "\nRemoval refunds $" + selected.refund() + ".";
        text += "\n" + describePollutionRate(Pollution.rateFor(selected));
        if (type.productionSeconds > 0) {
            text += "\nProduces " + type.productName + ".";
            text += String.format(Locale.US, "\nNext unit in %.1f seconds.", selected.secondsUntilProduction());
        }

        if (selected.upgraded()) {
            upgrade.setText("Fully upgraded");
            text += "\nPollution upgrade installed.";
        } else {
            upgrade.setText("Upgrade / $" + type.upgradeCost);
            text += "\nAfter upgrade\n" + describePollutionRate(Pollution.upgradedRateFor(type));
            if (cash >= type.upgradeCost) {
                upgrade.setDisabled(false);
            } else {
                text += "\nNot enough cash to upgrade.";
            }
        }
        details.setText(text);
    }

    private void updatePollutionDisplay() {
        double level = pollution.level();
        String quality = "CLEAN";
        Color airColor = Color.valueOf("a4db9b");
        if (level > Pollution.FINE_THRESHOLD) {
            quality = "HIGH";
            airColor = RED;
        } else if (level > Pollution.CLEAN_AIR_LIMIT) {
            quality = "MODERATE";
            airColor = Color.valueOf("e1b95b");
        }

        airQuality.setText(String.format(Locale.US, "%.1f / %.0f  %s", level, Pollution.MAX_POLLUTION, quality));
        airQuality.setColor(airColor);
        pollutionMeter.setValue((float) level);
        pollutionMeter.setColor(airColor);

        String fineStatus = "Fines above " + (int) Pollution.FINE_THRESHOLD;
        if (level > Pollution.FINE_THRESHOLD) {
            fineStatus = "Fine check in " + pollution.secondsUntilFineCheck() + "s";
        }
        String text = String.format(Locale.US, "Net change: %+.1f /sec", pollution.netRate(buildings));
        text += String.format(Locale.US, "\nNatural recovery: %.1f /sec", Pollution.NATURAL_RECOVERY_PER_SECOND);
        text += "\n" + fineStatus;
        text += "\nFines paid: $" + pollution.totalFines();
        pollutionDetails.setText(text);
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        for (Texture texture : machines.values()) {
            texture.dispose();
        }
        for (Texture tile : floorTiles) {
            tile.dispose();
        }
        hazard.dispose();
        wall.dispose();
        skin.dispose();
    }

    /** Draws the grid and machines and translates pointer positions into grid cells. */
    private final class FactoryFloor extends Widget {
        private float zoom = 1;
        private float panX = 0;
        private float panY = 0;
        private float tile = 40;
        private float originX;
        private float originY;
        private int hoverX = -1;
        private int hoverY = -1;
        private boolean dragging;
        private float dragX;
        private float dragY;
        FactoryFloor() {
            setTouchable(Touchable.enabled);
            addListener(new InputListener() {
                @Override
                public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                    stage.setScrollFocus(FactoryFloor.this);
                }
                @Override
                public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                    hoverX = -1;
                    hoverY = -1;
                    if (!dragging) {
                        stage.setScrollFocus(null);
                    }
                }
                @Override
                public boolean mouseMoved(InputEvent event, float x, float y) {
                    hover(x, y);
                    return true;
                }
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    if (button == Input.Buttons.MIDDLE) {
                        dragging = true;
                        dragX = x;
                        dragY = y;
                        return true;
                    }
                    if (button == Input.Buttons.RIGHT) {
                        inspect();
                        return true;
                    }
                    if (button != Input.Buttons.LEFT) {
                        return false;
                    }
                    hover(x, y);
                    Building existing = buildingAt(hoverX, hoverY);
                    if (tool != null) {
                        placeBuilding(tool, hoverX, hoverY);
                    } else {
                        selected = existing;
                    }
                    return true;
                }
                @Override
                public void touchDragged(InputEvent event, float x, float y, int pointer) {
                    if (dragging) {
                        panX += x - dragX;
                        panY += y - dragY;
                        dragX = x;
                        dragY = y;
                    }
                    hover(x, y);
                }
                @Override
                public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                    if (button == Input.Buttons.MIDDLE) {
                        dragging = false;
                    }
                }
                @Override
                public boolean scrolled(InputEvent event, float x, float y, float amountX, float amountY) {
                    float zoomChange = (float) Math.pow(1.1, -amountY);
                    zoom = zoom * zoomChange;
                    if (zoom < 0.65f) {
                        zoom = 0.65f;
                    }
                    if (zoom > 1.8f) {
                        zoom = 1.8f;
                    }
                    return true;
                }
            });
        }
        private void hover(float x, float y) {
            hoverX = MathUtils.floor((x - originX) / tile);
            hoverY = MathUtils.floor((y - originY) / tile);
        }
        private boolean inside(int x, int y) {
            return x >= 0 && y >= 0 && x < GRID_WIDTH && y < GRID_HEIGHT;
        }
        void resetView() {
            zoom = 1;
            panX = 0;
            panY = 0;
        }
        void updatePan(float delta) {
            if (Gdx.input.isKeyPressed(Input.Keys.A)) {
                panX += delta * 300;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.D)) {
                panX -= delta * 300;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.W)) {
                panY -= delta * 300;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.S)) {
                panY += delta * 300;
            }
        }
        void refreshHover() {
            Vector2 pointer = screenToLocalCoordinates(new Vector2(Gdx.input.getX(), Gdx.input.getY()));
            if (pointer.x >= 0 && pointer.x < getWidth() && pointer.y >= 0 && pointer.y < getHeight()) {
                hover(pointer.x, pointer.y);
            } else {
                hoverX = -1;
                hoverY = -1;
            }
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            Vector2 position = localToStageCoordinates(new Vector2());
            float x0 = position.x;
            float y0 = position.y;
            float horizontalTileSize = (getWidth() - 70) / GRID_WIDTH;
            float verticalTileSize = (getHeight() - 110) / GRID_HEIGHT;
            tile = (float) Math.floor(Math.min(horizontalTileSize, verticalTileSize) * zoom);
            if (tile < 14) {
                tile = 14;
            }
            originX = (float) Math.floor((getWidth() - tile * GRID_WIDTH) / 2 + panX);
            originY = (float) Math.floor((getHeight() - tile * GRID_HEIGHT) / 2 + panY);
            refreshHover();
            batch.flush();
            // Keep the zoomed map inside its panel so it does not cover the buttons.
            Rectangle scissor = new Rectangle();
            ScissorStack.calculateScissors(stage.getCamera(), batch.getTransformMatrix(),
                    new Rectangle(x0, y0, getWidth(), getHeight()), scissor);
            if (!ScissorStack.pushScissors(scissor)) {
                return;
            }

            drawFactoryRoom(batch, x0, y0);
            float left = x0 + originX;
            float bottom = y0 + originY;
            drawBuildings(batch, left, bottom);
            drawPlacementPreview(batch, left, bottom);
            drawFloorLabels(batch, x0, y0);
            batch.flush();
            ScissorStack.popScissors();
        }

        private void drawFactoryRoom(Batch batch, float x0, float y0) {
            fill(batch, Color.valueOf("202b30"), x0, y0, getWidth(), getHeight());
            float left = x0 + originX;
            float bottom = y0 + originY;
            float width = tile * GRID_WIDTH;
            float height = tile * GRID_HEIGHT;
            float border = tile / 4;
            fill(batch, Color.valueOf("10191e"), left - border - 4, bottom - border - 6,
                    width + border * 2 + 8, height + border * 2 + tile / 2 + 10);
            batch.setColor(Color.WHITE);
            for (int x = 0; x < GRID_WIDTH; x++) {
                batch.draw(hazard, left + x * tile, bottom - border, tile, border);
                batch.draw(hazard, left + x * tile, bottom + height, tile, border);
                batch.draw(wall, left + x * tile, bottom + height + border, tile, tile / 2);
            }
            for (int y = 0; y < GRID_HEIGHT; y++) {
                batch.draw(hazard, left - border, bottom + y * tile, border, tile);
                batch.draw(hazard, left + width, bottom + y * tile, border, tile);
                for (int x = 0; x < GRID_WIDTH; x++) {
                    int tileIndex = (x * 7 + y * 11) % floorTiles.length;
                    Texture floorTexture = floorTiles[tileIndex];
                    batch.draw(floorTexture, left + x * tile, bottom + y * tile, tile, tile);
                }
            }
        }

        private void drawBuildings(Batch batch, float left, float bottom) {
            for (Building building : buildings) {
                float x = left + building.x * tile;
                float y = bottom + building.y * tile;
                if (building == selected) {
                    outline(batch, Color.valueOf("f5d57b"), x + 1, y + 1, tile - 2, 2);
                }
                batch.setColor(Color.WHITE);
                batch.draw(machines.get(building.type), x, y, tile, tile);
                if (building.upgraded()) {
                    fill(batch, Color.valueOf("192228"), x + tile - 10, y + tile - 10, 8, 8);
                    fill(batch, GREEN, x + tile - 8, y + tile - 8, 4, 4);
                }
            }
        }

        private void drawPlacementPreview(Batch batch, float left, float bottom) {
            if (inside(hoverX, hoverY)) {
                float x = left + hoverX * tile;
                float y = bottom + hoverY * tile;
                Color previewColor = MUTED;
                if (tool != null) {
                    boolean valid = canPlace(tool, hoverX, hoverY);
                    previewColor = RED;
                    if (valid) {
                        previewColor = Color.valueOf("a4db9b");
                    }
                    // A tinted sprite previews the actual machine, including on blocked tiles.
                    batch.setColor(previewColor.r, previewColor.g, previewColor.b, .65f);
                    batch.draw(machines.get(tool), x, y, tile, tile);
                }
                outline(batch, previewColor, x + 1, y + 1, tile - 2, 2);
            }
        }

        private void drawFloorLabels(Batch batch, float x0, float y0) {
            batch.setColor(Color.WHITE);
            BitmapFont font = skin.getFont("default-font");
            font.setColor(MUTED);
            font.draw(batch, "FACTORY FLOOR", x0 + 16, y0 + getHeight() - 16);
            font.draw(batch, "WASD / middle drag: pan   Scroll: zoom   Right click: inspect", x0 + 16, y0 + 22);
            font.setColor(Color.WHITE);
        }

        private void fill(Batch batch, Color color, float x, float y, float width, float height) {
            batch.setColor(color);
            batch.draw(skin.get("white", Texture.class), x, y, width, height);
        }

        private void outline(Batch batch, Color color, float x, float y, float size, float thickness) {
            fill(batch, color, x, y, size, thickness);
            fill(batch, color, x, y + size - thickness, size, thickness);
            fill(batch, color, x, y, thickness, size);
            fill(batch, color, x + size - thickness, y, thickness, size);
        }
    }
}
