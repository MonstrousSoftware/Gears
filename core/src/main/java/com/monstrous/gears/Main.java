package com.monstrous.gears;

import com.badlogic.gdx.Game;
import com.monstrous.gears.screens.GameScreen;
import com.monstrous.gears.screens.LoadAssetsScreen;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {
    static public boolean DEBUG = false;

    @Override
    public void create() {
        if(DEBUG)
            setScreen(new GameScreen());
        else
            setScreen(new LoadAssetsScreen(this));
       }
}
