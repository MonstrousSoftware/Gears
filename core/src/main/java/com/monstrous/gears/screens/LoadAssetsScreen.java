package com.monstrous.gears.screens;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.monstrous.gears.Main;


// Screen to show while loading assets.
// on web this screen is to get a user key press, so we can start playing sound
// also shows progress on asset loading.
// This screen cannot use any assets that are to be loaded.

public class LoadAssetsScreen extends ScreenAdapter {

    private final Main game;
    private Stage stage;
    private Skin skin;
    private Texture textureLogo;
    private Texture textureText;
    private Label prompt;
    private float timer;


    public LoadAssetsScreen(Main game) {
        this.game = game;
    }


    @Override
    public void show() {
        skin = new Skin(Gdx.files.internal("skin/khronos.json"));
        stage = new Stage(new ScreenViewport());

        textureLogo =  new Texture(Gdx.files.internal("images/monstrous.png"));
        Image logo = new Image( new TextureRegion(textureLogo));

        textureText =  new Texture(Gdx.files.internal("images/monstrous-software-presents.png"));

        prompt = new Label("Continue",skin, "default");
        prompt.setColor(Color.DARK_GRAY);
        prompt.setVisible(false);

        Table ms = new Table();
        ms.add(logo).pad(10).row();
        ms.add(new Image(new TextureRegion(textureText))).pad(10);

        Table screenTable = new Table();
        screenTable.setFillParent(true);
        screenTable.add(ms).pad(10).expandY().row();
        screenTable.add(prompt).bottom().pad(60);
        screenTable.pack();

        stage.addActor(screenTable);


        timer = 0;
    }


    @Override
    public void render(float deltaTime) {
        super.render(deltaTime);


            prompt.setVisible(true);
            timer += deltaTime;
            if((timer > 4f && Gdx.app.getType() != Application.ApplicationType.WebGL)       // force an input for web client before proceeding
                ||  Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY)
                ||  Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)
                ||  Gdx.input.isTouched()){

                //game.onLoadingComplete();
                game.setScreen(new TitleScreen(game));
                return;
            }


        ScreenUtils.clear(.4f, .7f, .9f, 1f);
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
        textureLogo.dispose();
        textureText.dispose();
    }

}
