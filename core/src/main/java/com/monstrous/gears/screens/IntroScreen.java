package com.monstrous.gears.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.monstrous.gears.Main;


public class IntroScreen extends ScreenAdapter {

    private final Main game;
    private Stage stage;
    private Skin skin;
    private Texture texture;
    private TextButton button;
    private float timer;
    private Music narration;


    public IntroScreen(Main game) {
        this.game = game;
    }


    @Override
    public void show() {
        skin = new Skin(Gdx.files.internal("skin/khronos.json"));
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        texture =  new Texture(Gdx.files.internal("images/intro.jpg"));
        Image logo = new Image( new TextureRegion(texture));

        button = new TextButton("Continue",skin, "default");

        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(new GameScreen());
            }
        });

        Table screenTable = new Table();
        screenTable.setFillParent(true);
        screenTable.add(logo).width(stage.getWidth()).height(stage.getHeight());
        //screenTable.add(button).height(100).pad(20);
        screenTable.pack();

        stage.addActor(screenTable);

        Table screenTable2 = new Table();
        screenTable2.setFillParent(true);
        screenTable2.add(button).height(100).pad(20).bottom().expandY();
        stage.addActor(screenTable2);


        timer = 0;
        narration = Gdx.audio.newMusic(Gdx.files.internal("sound/introduction.mp3"));
        narration.play();
    }


    @Override
    public void render(float deltaTime) {
        super.render(deltaTime);

        timer += deltaTime;

        ScreenUtils.clear(Color.BLACK);
        stage.act(deltaTime);
        stage.draw();
    }

    @Override
    public void resize(int w, int h) {
        stage.getViewport().update(w, h, true);
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        texture.dispose();
        narration.dispose();
    }

}
