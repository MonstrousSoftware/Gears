package com.monstrous.gears.world;

import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

public class Populator {
    public static float GEAR_DY = 0.3f; // distance between 2 gears on a spindle

    public static void populate(World world, Array<Rotator> rotators, Array<Slider> sliders, Array<ConnectingRod> connectors) {
        world.clear();
        rotators.clear();
        world.spawnObject("arena", new Vector3(0,0,0));

        float ht = 4.0f;
        float ratio = 0.7f;
        float x = 0;

        GameObject g = world.spawnObject("bevelGear", new Vector3(0,ht-0.5f,0));
        Rotator r = new Rotator(g, ratio);
        r.axis = 0;
        rotators.add(r);

        g = world.spawnObject("crank", new Vector3(0,ht-0.5f,0));
        r = new Rotator(g, ratio);
        r.axis = 0;
        rotators.add(r);

        g = world.spawnObject("piston", new Vector3(-3.5f,ht-0.5f,-5));
        Slider s = new Slider(g);
        s.axis = 2;
        sliders.add(s);

        g = world.spawnObject("connectingRod", new Vector3(-3.5f,ht-0.5f,0));
        ConnectingRod rod = new ConnectingRod(g, r, s);
        connectors.add(rod);

        world.spawnObject("engine", new Vector3(-3.5f,ht-0.5f,-12));

        GameObject z = world.spawnObject("zodiacInner", new Vector3(0,0,0));
        r = new Rotator(z, 0.01f);
        rotators.add(r);
        world.spawnObject("zodiacOuter", new Vector3(0,0,0));


        for(int i = 0; i < 12; i++) {
            addSpindle(world, rotators, ht, ratio, x);
            ht += GEAR_DY;
            ratio = -2f * ratio;
            x += 1.5f;
        }
//        addSpindle(world, rotators, ht, ratio, x);
//        ht += GEAR_DY; ratio = -2f* ratio; x += 1.5f;
//        addSpindle(world, rotators, ht, ratio, x);
//        ht += GEAR_DY; ratio = -2f* ratio; x += 1.5f;
//        addSpindle(world, rotators, ht, ratio, x);
//        ht += GEAR_DY; ratio = -2f* ratio; x += 1.5f;
//        addSpindle(world, rotators, ht, ratio, x);
//        ht += GEAR_DY; ratio = -2f* ratio; x += 1.5f;
//        addSpindle(world, rotators, ht, ratio, x);

    }

    private static void addSpindle(World world, Array<Rotator> rotators, float height, float ratio, float x){

        GameObject g1 = world.spawnObject("rod", new Vector3(x,0,0));
        GameObject g2 = world.spawnObject("gear10", new Vector3(x,height,0));
        GameObject g3 = world.spawnObject("gear20", new Vector3(x,height+GEAR_DY,0));
        rotators.add(new Rotator(g1, ratio));
        rotators.add(new Rotator(g2, ratio));
        rotators.add(new Rotator(g3, ratio));
    }
}
