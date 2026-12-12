package com.monstrous.gears;

import com.badlogic.gdx.Game;
import com.monstrous.gears.screens.GameScreen;
import com.monstrous.gears.screens.LoadAssetsScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    @Override
//    //public void create() {
//        setScreen(new LoadAssetsScreen(this));
//    }
    public void create() {
        setScreen(new GameScreen());
    }
}
