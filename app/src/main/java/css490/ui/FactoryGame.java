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
import java.util.EnumMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The building and camera prototype for weeks one and two. */
public final class FactoryGame extends ApplicationAdapter {
    private static final Color INK = Color.valueOf("e3dfc7"), MUTED = Color.valueOf("a5afa2"),
            GREEN = Color.valueOf("dcbb69"), RED = Color.valueOf("ee9381");
    private static final int GRID_WIDTH = 16;
    private static final int GRID_HEIGHT = 16;
    private final List<Building> buildings = new ArrayList<>();
    private int cash = 1200;
    private String message = "Choose a building to start your factory.";
    private final Map<BuildingType, Texture> machines = new EnumMap<>(BuildingType.class);
    private final Texture[] floorTiles = new Texture[4];
    private Texture hazard;
    private Texture wall;
    private Stage stage;
    private Skin skin;
    private FactoryFloor floor;
    private BuildingType tool;
    private Building selected;
    private Label money, details, status;
    private TextButton remove;
    private final Map<BuildingType, TextButton> buildButtons = new EnumMap<>(BuildingType.class);

    @Override public void create() {
        skin = createSkin();
        stage = new Stage(new ScreenViewport());
        loadArt();
        buildInterface();
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int key) {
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
            if (building.x == x && building.y == y) return building;
        }
        return null;
    }

    private String placementProblem(BuildingType type, int x, int y) {
        if (type == null) return "Select a building first.";
        if (x < 0 || y < 0 || x >= GRID_WIDTH || y >= GRID_HEIGHT) {
            return "Choose a tile inside the factory grid.";
        }
        if (buildingAt(x, y) != null) return "That tile is already occupied.";
        if (cash < type.cost) return "You need $" + type.cost + " to build " + type.label + ".";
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

    private void removeSelectedBuilding() {
        if (selected == null) return;
        buildings.remove(selected);
        cash += selected.refund();
        message = "Removed " + selected.type.label + ". Refunded $" + selected.refund() + ".";
        selected = null;
    }

    private void inspect() {
        tool = null;
        selected = null;
    }

    private Skin createSkin() {
        Skin s = new Skin();
        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE); pixel.fill();
        s.add("white", new Texture(pixel)); pixel.dispose();
        BitmapFont font = new BitmapFont();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        font.setUseIntegerPositions(true);
        s.add("default-font", font);
        s.add("default", new Label.LabelStyle(font, INK));
        TextButton.TextButtonStyle buttons = new TextButton.TextButtonStyle();
        buttons.font = font; buttons.fontColor = INK; buttons.disabledFontColor = Color.valueOf("637d7b");
        buttons.up = drawable(s, "3d4b4d", 9);
        buttons.over = drawable(s, "58665c", 9);
        buttons.down = drawable(s, "515c43", 9);
        buttons.disabled = drawable(s, "2e383d", 9);
        s.add("default", buttons);
        return s;
    }

    private Drawable drawable(Skin s, String hex, int padding) {
        String key = "bevel-" + hex;
        if (!s.has(key, Texture.class)) {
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
            s.add(key, texture);
        }
        NinePatchDrawable result = new NinePatchDrawable(new NinePatch(s.get(key, Texture.class), 2, 2, 2, 2));
        result.setLeftWidth(padding);
        result.setRightWidth(padding);
        result.setTopHeight(padding);
        result.setBottomHeight(padding);
        return result;
    }

    private Table panel(String title) {
        Table t = new Table();
        t.background(drawable(skin, "29353b", 0));
        t.pad(13); t.defaults().left().spaceBottom(7);
        if (title != null) { t.add(text(title, GREEN)).growX().row(); }
        return t;
    }

    private Label text(String value, Color color) {
        Label l = new Label(value, skin); l.setColor(color); return l;
    }

    private Label wrapped(String value, Color color) {
        Label l = text(value, color); l.setWrap(true); return l;
    }

    private TextButton button(String title, Runnable callback) {
        TextButton b = new TextButton(title, skin);
        b.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) { callback.run(); }
        });
        return b;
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
        root.add(header).colspan(2).growX().height(60).row();

        Table sidebar = panel("Build");
        sidebar.top();
        sidebar.add(wrapped("Choose a building, then click an empty tile.", MUTED)).growX().row();
        sidebar.add(button("Inspect / select", this::inspect)).growX().row();
        for (BuildingType type : BuildingType.values()) {
            TextButton build = button(type.label + "  $" + type.cost, () -> {
                tool = type;
                selected = null;
            });
            build.clearChildren();
            build.add(new Image(machines.get(type))).size(32).padRight(8);
            build.add(build.getLabel()).expandX().left();
            buildButtons.put(type, build);
            sidebar.add(build).growX().height(46).row();
        }
        sidebar.add(text("Selection", GREEN)).padTop(12).row();
        details = wrapped("", INK);
        sidebar.add(details).growX().row();
        remove = button("Remove", this::removeSelectedBuilding);
        sidebar.add(remove).growX().row();
        root.add(sidebar).width(240).growY();

        floor = new FactoryFloor();
        root.add(floor).grow().minSize(300, 250).row();
        status = text("", MUTED);
        root.add(status).colspan(2).growX().height(24);
    }

    @Override public void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), .25f);
        floor.updatePan(delta);
        refresh();
        ScreenUtils.clear(Color.valueOf("192228"));
        stage.act(delta);
        stage.draw();
    }

    private void refresh() {
        money.setText("Cash  $" + cash);
        for (BuildingType type : BuildingType.values()) {
            buildButtons.get(type).setText((tool == type ? "> " : "") + type.label + "  $" + type.cost);
        }
        if (tool != null) {
            details.setText(tool.label + " costs $" + tool.cost + ".\nGreen tiles are valid. Red tiles are blocked.");
        } else if (selected != null) {
            details.setText(selected.type.label + " at (" + selected.x + ", " + selected.y + ").\nRemoval refunds $" + selected.refund() + ".");
        } else {
            details.setText("Click a placed building to select it for removal.");
        }
        remove.setDisabled(selected == null);
        status.setText(message);
    }

    @Override public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void dispose() {
        stage.dispose();
        machines.values().forEach(Texture::dispose);
        for (Texture tile : floorTiles) tile.dispose();
        hazard.dispose();
        wall.dispose();
        skin.dispose();
    }

    /** Draws the grid and machines and translates pointer positions into grid cells. */
    private final class FactoryFloor extends Widget {
        private float zoom = 1, panX, panY, tile = 40, originX, originY;
        private int hoverX = -1, hoverY = -1;
        private boolean dragging;
        private float dragX, dragY;
        FactoryFloor() {
            setTouchable(Touchable.enabled);
            addListener(new InputListener() {
                @Override public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) { stage.setScrollFocus(FactoryFloor.this); }
                @Override public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) { hoverX = -1; hoverY = -1; if (!dragging) stage.setScrollFocus(null); }
                @Override public boolean mouseMoved(InputEvent event, float x, float y) { hover(x, y); return true; }
                @Override public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    if (button == Input.Buttons.MIDDLE) { dragging = true; dragX = x; dragY = y; return true; }
                    if (button == Input.Buttons.RIGHT) { tool = null; selected = null; return true; }
                    if (button != Input.Buttons.LEFT) return false;
                    hover(x, y);
                    Building existing = buildingAt(hoverX, hoverY);
                    if (tool != null) {
                        placeBuilding(tool, hoverX, hoverY);
                    } else {
                        selected = existing;
                    }
                    return true;
                }
                @Override public void touchDragged(InputEvent event, float x, float y, int pointer) {
                    if (dragging) { panX += x - dragX; panY += y - dragY; dragX = x; dragY = y; }
                    hover(x, y);
                }
                @Override public void touchUp(InputEvent event, float x, float y, int pointer, int button) { if (button == Input.Buttons.MIDDLE) dragging = false; }
                @Override public boolean scrolled(InputEvent event, float x, float y, float amountX, float amountY) {
                    zoom = MathUtils.clamp(zoom * (float) Math.pow(1.1, -amountY), .65f, 1.8f); return true;
                }
            });
        }
        private void hover(float x, float y) { hoverX = MathUtils.floor((x - originX) / tile); hoverY = MathUtils.floor((y - originY) / tile); }
        private boolean inside(int x, int y) { return x >= 0 && y >= 0 && x < GRID_WIDTH && y < GRID_HEIGHT; }
        void resetView() {
            zoom = 1;
            panX = 0;
            panY = 0;
        }
        void updatePan(float delta) {
            if (Gdx.input.isKeyPressed(Input.Keys.A)) panX += delta * 300;
            if (Gdx.input.isKeyPressed(Input.Keys.D)) panX -= delta * 300;
            if (Gdx.input.isKeyPressed(Input.Keys.W)) panY -= delta * 300;
            if (Gdx.input.isKeyPressed(Input.Keys.S)) panY += delta * 300;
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

        @Override public void draw(Batch batch, float parentAlpha) {
            Vector2 position = localToStageCoordinates(new Vector2());
            float x0 = position.x, y0 = position.y;
            tile = Math.max(14, (float) Math.floor(Math.min((getWidth() - 70) / GRID_WIDTH,
                    (getHeight() - 110) / GRID_HEIGHT) * zoom));
            originX = (float) Math.floor((getWidth() - tile * GRID_WIDTH) / 2 + panX);
            originY = (float) Math.floor((getHeight() - tile * GRID_HEIGHT) / 2 + panY);
            refreshHover();
            batch.flush();
            Rectangle scissor = new Rectangle();
            ScissorStack.calculateScissors(stage.getCamera(), batch.getTransformMatrix(),
                    new Rectangle(x0, y0, getWidth(), getHeight()), scissor);
            if (!ScissorStack.pushScissors(scissor)) return;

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
                    batch.draw(floorTiles[Math.floorMod(x * 7 + y * 11, floorTiles.length)], left + x * tile, bottom + y * tile, tile, tile);
                }
            }
            for (Building building : buildings) {
                float x = left + building.x * tile;
                float y = bottom + building.y * tile;
                if (building == selected) {
                    outline(batch, Color.valueOf("f5d57b"), x + 1, y + 1, tile - 2, 2);
                }
                batch.setColor(Color.WHITE);
                batch.draw(machines.get(building.type), x, y, tile, tile);
            }
            if (inside(hoverX, hoverY)) {
                float x = left + hoverX * tile;
                float y = bottom + hoverY * tile;
                Color previewColor = MUTED;
                if (tool != null) {
                    boolean valid = canPlace(tool, hoverX, hoverY);
                    previewColor = valid ? Color.valueOf("a4db9b") : RED;
                    // A tinted sprite previews the actual machine, including on blocked tiles.
                    batch.setColor(previewColor.r, previewColor.g, previewColor.b, .65f);
                    batch.draw(machines.get(tool), x, y, tile, tile);
                }
                outline(batch, previewColor, x + 1, y + 1, tile - 2, 2);
            }
            batch.setColor(Color.WHITE);
            BitmapFont font = skin.getFont("default-font");
            font.setColor(MUTED);
            font.draw(batch, "FACTORY FLOOR", x0 + 16, y0 + getHeight() - 16);
            font.draw(batch, "WASD / middle drag: pan   Scroll: zoom   Right click: inspect", x0 + 16, y0 + 22);
            font.setColor(Color.WHITE);
            batch.flush();
            ScissorStack.popScissors();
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
