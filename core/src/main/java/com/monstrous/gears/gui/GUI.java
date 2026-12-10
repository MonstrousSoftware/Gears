package com.monstrous.gears.gui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.monstrous.gears.GameScreen;
import com.monstrous.gears.world.World;

public class GUI implements Disposable {

    public Stage stage;
    private Skin skin;
    private World world;
    private GameScreen screen;
    private Label soulsLabel, yearsLabel, fuelLabel, waterLabel;

    public GUI(World world, GameScreen screen) {
        this.world = world;
        this.screen = screen;
        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("skin/khronos.json"));
        //skin = Main.assets.skin;

        soulsLabel = new Label("0", skin);
        yearsLabel = new Label("0", skin);
        fuelLabel = new Label("0", skin);
        waterLabel = new Label("0", skin);
    }

    private void rebuild() {
        stage.clear();

        Table screenTable = new Table();
        screenTable.setFillParent(true);
        //screenTable.setDebug(true);




        // 3 columns in top table

        // top status line
        Table t1 = new Table();
        t1.add(new Label("Souls: ", skin)).pad(15);
        t1.add(soulsLabel).pad(15);
        screenTable.add(t1).left();

        screenTable.add().expandX();

        Table t2 = new Table();
        t2.add(new Label("Years: ", skin)).pad(15);
        t2.add(yearsLabel).pad(15);
        screenTable.add(t2).right();
        screenTable.row();

        // stats table
        Table stats = new Table();
        stats.add(new Label("Water: ", skin)).pad(5);
        stats.add(waterLabel).pad(5);
        stats.add(new Label("/ 10", skin)).pad(5).left().row();
        stats.add(new Label("Fuel: ", skin)).pad(5);
        stats.add(fuelLabel).pad(5);
        stats.add(new Label("/ 10", skin)).pad(5).left().row();

        screenTable.add(stats).pad(20).top();

        TextButton buttonTurn = new TextButton("Turn", skin);
        TextButton buttonWater = new TextButton("Buy Water", skin);
        TextButton buttonFuel = new TextButton("Buy Fuel", skin);
        TextButton buttonEngine = new TextButton("Buy Engine", skin);
        TextButton buttonGears = new TextButton("Buy Gears", skin);

        // Button bar
        Table buttons = new Table();
        buttons.add(buttonTurn);
        buttons.add(buttonWater);
        buttons.add(buttonFuel);
        buttons.add(buttonEngine);
        buttons.add(buttonGears);


        screenTable.add(buttons).colspan(3).bottom().left().expandY();

        //screenTable.add().bottom().left().expandY();

        stage.addActor(screenTable);
    }

    public void render(float deltaTime) {
        stage.act(deltaTime);
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        rebuild();
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
