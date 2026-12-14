package com.monstrous.gears.gui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.monstrous.gears.Main;
import com.monstrous.gears.screens.GameScreen;
import com.monstrous.gears.world.World;

public class GUI implements Disposable {

    public Stage stage;
    private Skin skin;
    private World world;
    private GameScreen screen;
    private Label soulsLabel, yearsLabel, fuelLabel, waterLabel, powerLabel;
    private Label endLabel;
    private Label fpsLabel;
    private TextButton buttonTurn;
    private TextButton buttonWater;
    private TextButton buttonFuel;
    private TextButton buttonEngine;
    private TextButton buttonGears;
    private TextTooltip gearTip;
    private Sound buttonSound;

    public GUI(World world, GameScreen screen) {
        this.world = world;
        this.screen = screen;
        //stage = new Stage(new ScreenViewport());
        stage = new Stage(new ExtendViewport(1280, 960));
        skin = new Skin(Gdx.files.internal("skin/khronos.json"));
        //skin = Main.assets.skin;

        soulsLabel = new Label("0", skin);
        yearsLabel = new Label("0", skin);
        fuelLabel = new Label("0", skin);
        waterLabel = new Label("0", skin);
        powerLabel = new Label("0", skin);
        fpsLabel = new Label("0", skin);

        endLabel = new Label("", skin);
        endLabel.setColor(Color.GOLD);
        endLabel.setAlignment(Align.center);
        buttonSound = Gdx.audio.newSound(Gdx.files.internal("sound/click_002.ogg"));

        makeButtons();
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
        t2.add(yearsLabel).width(100).pad(15);
        screenTable.add(t2).right();
        screenTable.row();

        // stats table
        Table stats = new Table();
        if(world.haveEngine) {
            stats.add(new Label("Water: ", skin)).pad(5);
            stats.add(waterLabel).width(20).pad(5);
            stats.add(new Label("/ 10", skin)).pad(5).left().row();
            stats.add(new Label("Fuel: ", skin)).pad(5);
            stats.add(fuelLabel).width(20).pad(5);
            stats.add(new Label("/ 10", skin)).pad(5).left().row();
            stats.add(new Label("Engine: ", skin)).pad(5);
            stats.add(powerLabel).width(30).pad(5);
            stats.add(new Label(" %", skin)).pad(5).left().row();
        }
        if(Main.DEBUG) {
            stats.add(fpsLabel).width(30).pad(5);
            stats.add(new Label(" FPS", skin)).pad(5).left().row();
        }


        screenTable.add(stats).bottom().pad(20);

        screenTable.add(endLabel).expandY();

        screenTable.row();


        // Button bar
        Table buttons = new Table();
        buttons.add(buttonTurn);
        if(world.haveEngine) {
            buttons.add(buttonWater);
            buttons.add(buttonFuel);
        }
        if(!world.haveEngine)
            buttons.add(buttonEngine);
        if(world.numGears < World.MAX_GEARS)
            buttons.add(buttonGears);


        screenTable.add(buttons).colspan(3).bottom();

        stage.addActor(screenTable);
    }


    private void makeButtons(){
        buttonTurn = new TextButton("Turn", skin);
        TextTooltip tip = new TextTooltip("Hold the button down to turn the crank.", skin);
        buttonTurn.addListener(tip);

        buttonWater = new TextButton("Buy Water", skin);
        tip = new TextTooltip("Water for the steam engine. 1 soul per liter.", skin);
        buttonWater.addListener(tip);

        buttonFuel = new TextButton("Buy Fuel", skin);
        tip = new TextTooltip("Fuel for the steam engine. 10 souls per liter.", skin);
        buttonFuel.addListener(tip);

        buttonEngine = new TextButton("Buy Engine", skin);
        tip = new TextTooltip("Buy a steam engine to turn the crank (50 souls). An engine needs water and fuel to run.", skin);
        buttonEngine.addListener(tip);

        buttonGears = new TextButton("Buy Gears", skin);
        gearTip = new TextTooltip("Extra gears make rotations faster. Price start at 20 souls.", skin);
        buttonGears.addListener(gearTip);

        buttonTurn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                buttonSound.play();
            }
        });

        buttonWater.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                buttonSound.play();
                world.buyWater();

            }
        });

        buttonFuel.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                buttonSound.play();
                world.buyFuel();
            }
        });


        buttonEngine.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                buttonSound.play();
                world.buyEngine();
                rebuild();
            }
        });

        buttonGears.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                buttonSound.play();
                world.buyGears();
                gearTip.setActor(new Label("Price is "+world.nextGearCost()+" souls.", skin, "small"));
                if(world.numGears >= World.MAX_GEARS)
                    rebuild();
            }
        });
    }

    private void update(float deltaTime){
        buttonWater.setDisabled(world.souls < World.COST_WATER);
        buttonFuel.setDisabled(world.souls < World.COST_FUEL);
        buttonEngine.setDisabled(world.souls < World.COST_ENGINE);
        buttonGears.setDisabled(world.souls < world.nextGearCost());

        if(buttonTurn.isPressed())
            world.move(deltaTime*0.2f);
        soulsLabel.setText(world.souls);
        yearsLabel.setText((int) world.years);
        waterLabel.setText((int) world.water);
        fuelLabel.setText((int)(world.fuel + 0.5f));        // round 0.5 up
        powerLabel.setText((int) (world.engineSpeed * 100));

        if(Main.DEBUG)
            fpsLabel.setText(Gdx.graphics.getFramesPerSecond());

        if(world.years > 1000)
            endLabel.setText(TEXT);
    }

    public void render(float deltaTime) {
        update(deltaTime);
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
        buttonSound.dispose();
    }

    public String TEXT = "AND SO THE STARS GLIDE\nFOREVER MORE ACROSS THE SKY\nWHILE THE WORLD PROGRESSES\nAND MORE SOULS PERISH\nAS KHRONOS LABOURS\nINTO ETERNITY.";
}
