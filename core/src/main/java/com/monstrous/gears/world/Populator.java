package com.monstrous.gears.world;

import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

public class Populator {
    public static float BASE_RATIO = 0.7f;
    public static float GEAR_DY = 0.3f; // distance between 2 gears on a spindle
    public static int MAX_SPINDLES = 7;

    public Rotator crankRotator;
    public Rotator zodiacRotator;
    public Rotator tallGear;
    public Rotator[] groundGears = new Rotator[MAX_SPINDLES+1];

    public void populate(World world, Array<Rotator> rotators, Array<Slider> sliders, Array<ConnectingRod> connectors) {
        world.clear();
        rotators.clear();
        world.spawnObject("arena", new Vector3(0,0,0));

        float ht = 4.0f;
        float ratio = BASE_RATIO;
        float x = 0;

        GameObject g = world.spawnObject("bevelGear", new Vector3(0,ht-0.5f,0));
        Rotator r = new Rotator(g, ratio);
        r.axis = 0;
        rotators.add(r);

        world.spawnObject("support", new Vector3(0,ht-0.5f,0));

        g = world.spawnObject("crank", new Vector3(0,ht-0.5f,0));
        crankRotator = new Rotator(g, ratio);
        crankRotator.axis = 0;
        rotators.add(crankRotator);

        float zodiacX = MAX_SPINDLES * 1.5f;
        GameObject z = world.spawnObject("zodiacInner", new Vector3(zodiacX,0,0));
        zodiacRotator = new Rotator(z, ratio);
        rotators.add(zodiacRotator);
        world.spawnObject("zodiacOuter", new Vector3(zodiacX,0,0));



        for(int i = 0; i <= MAX_SPINDLES; i++)
            addGroundGear(i, world, rotators, ratio );
        GameObject tg = world.spawnObject("tallGear10", new Vector3(1.5f,0,0));
        tallGear = new Rotator(tg, ratio);
        rotators.add(tallGear);

        addGears(0, world, rotators);
        setGearing(1);
    }

    private void addSpindle(World world, Array<Rotator> rotators, float height, float ratio, float x){
        GameObject g1 = world.spawnObject("rod", new Vector3(x,0,0));
        GameObject g2 = world.spawnObject("gear10", new Vector3(x,height,0));
        GameObject g3 = world.spawnObject("gear20", new Vector3(x,height+GEAR_DY,0));
        rotators.add(new Rotator(g1, ratio));
        rotators.add(new Rotator(g2, ratio));
        rotators.add(new Rotator(g3, ratio));
    }

    private void addGroundGear(int index, World world, Array<Rotator> rotators,  float ratio){
        ratio = index % 2 == 0 ? ratio : -ratio;
        float x = 1.5f * index;
        GameObject g1 = world.spawnObject("groundGear", new Vector3(x,0,0));
        groundGears[index] = new Rotator(g1, ratio);
        rotators.add( groundGears[index] );
    }

    public void addEngine(World world,  Array<Slider> sliders, Array<ConnectingRod> connectors){
        float ht = 4.0f;
        GameObject g = world.spawnObject("piston", new Vector3(-3.5f,ht-0.5f,-5));
        Slider s = new Slider(g);
        s.axis = 2;
        sliders.add(s);

        g = world.spawnObject("connectingRod", new Vector3(-3.5f,ht-0.5f,0));
        ConnectingRod rod = new ConnectingRod(g, crankRotator, s);
        connectors.add(rod);

        world.spawnObject("engine", new Vector3(-3.5f,ht-0.5f,-12.5f));
        rod.update();
    }

    public void addGears(int gearIndex, World world, Array<Rotator> rotators){
        float ht = 4.0f;
        float ratio = BASE_RATIO;
        float x = 0;

        for(int i = 0; i < gearIndex; i++) {
            //addSpindle(world, rotators, ht, ratio, x);
            ht += GEAR_DY;
            ratio = -2f * ratio;
            x += 1.5f;
        }

        addSpindle(world, rotators, ht, ratio, x);


        x += 1.5f;
        ratio = -2*ratio;
        GameObject g1 = world.spawnObject("rod", new Vector3(x,0,0));
        rotators.add(new Rotator(g1, ratio));
        tallGear.gameObject.scene.modelInstance.transform.setTranslation(x, ht+0.25f, 0);
        tallGear.ratio = ratio;

        world.removeObject(groundGears[gearIndex].gameObject);

        for(int i = gearIndex+1; i <= MAX_SPINDLES; i++)
        {

            groundGears[i].ratio = ratio;
            ratio *= -1;
        }
    }

    public void setGearing(int numGears){
        zodiacRotator.ratio = -BASE_RATIO * (float)Math.pow(2.0, numGears-1);
    }
}
