package com.monstrous.gears.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.monstrous.gears.Main;
import net.mgsx.gltf.loaders.gltf.GLTFLoader;
import net.mgsx.gltf.scene3d.scene.Scene;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

public class World implements Disposable {
    public static int MAX_GEARS = 7;

    public static int COST_WATER = 1;
    public static int COST_FUEL = 10;
    public static int COST_ENGINE = 50;
    public static int COST_GEARS = 20;



    public int souls;
    public float years;
    public float water;
    public float fuel;
    private float timeToNextSoul;
    public boolean haveEngine;
    public int numGears;
    private final Array<GameObject> gameObjects;
    private final SceneAsset sceneAsset;
    private boolean isDirty;
    private Array<Rotator> rotators;
    private Array<Slider> sliders;
    private Array<ConnectingRod> connectors;
    public Populator populator;
    public float engineSpeed;
    public float gameTime;
    public boolean gearsRotating;

    public World(String modelFileName) {
        gameObjects = new Array<>();
        sceneAsset = new GLTFLoader().load(Gdx.files.internal(modelFileName));
        for(Node node : sceneAsset.scene.model.nodes){  // print some debug info
            Gdx.app.log("Node ", node.id);
        }
        rotators = new Array<>();
        sliders = new Array<>();
        connectors = new Array<>();

        souls = Main.DEBUG ? 1000 : 0;
        years = 0;
        water = 0;
        fuel = 0;
        timeToNextSoul = 0.1f;
        haveEngine = false;
        numGears = 1;
        engineSpeed = 0;
        gameTime = 0;

        populator = new Populator();
        populator.populate(this, rotators, sliders, connectors);
    }

    public boolean isDirty(){
        return isDirty;
    }

    public void setClean(){
        isDirty = false;
    }

    public void clear() {
        gameObjects.clear();
        isDirty = true;
    }
    public int getNumGameObjects() {
        return gameObjects.size;
    }

    public GameObject getGameObject(int index) {
        return gameObjects.get(index);
    }

    public GameObject spawnObject(String name, Vector3 position){
        Scene scene = new Scene(sceneAsset.scene, name);
        if(scene.modelInstance.nodes.size == 0){
            Gdx.app.error("Cannot find node in GLTF", name);
            return null;
        }
        scene.modelInstance.transform.translate(position);
        GameObject go = new GameObject(scene);
        gameObjects.add(go);
        isDirty = true;
        return go;
    }

    public void removeObject(GameObject gameObject){
        gameObjects.removeValue(gameObject, true);
        isDirty = true;
    }

    public void move(float deltaRotation){
        gameTime += deltaRotation;
        for(Rotator r : rotators){
            r.update(deltaRotation);
        }
        for(ConnectingRod c : connectors){
            c.update();
        }
    }

    private void updateEngine( float deltaTime ){
        if(!haveEngine)
            return;

        // more gears means more load, means more consumption and slower to start/top
        float engineLoad = (float) numGears;
        if(fuel < 0.1f || water < 0.1f){
            engineSpeed = Math.max(engineSpeed - deltaTime * 0.01f * engineLoad, 0.0f);
        } else {
            engineSpeed = Math.min(engineSpeed + deltaTime * 0.1f * engineLoad, 1.0f);
            fuel -= 0.02f * engineLoad * engineSpeed * deltaTime;
            if(fuel < 0)
                fuel = 0;

            water -= 0.04f* engineLoad * engineSpeed * deltaTime;
            if(water < 0)
                water = 0;
        }
    }

    public void update( float deltaTime ) {
        updateEngine(deltaTime);
        if(years > 1000)
            engineSpeed = 1f;
        move(deltaTime * engineSpeed);
        float gameTimePassed = populator.zodiacRotator.revolutions - years;
        years = Math.abs(populator.zodiacRotator.revolutions);

        gearsRotating = (gameTimePassed > 0f);

        timeToNextSoul -= gameTimePassed;
        if(timeToNextSoul < 0f){
            timeToNextSoul = MathUtils.random(1f/20f);  // in game years
            souls++;
        }
    }

    public void buyWater(){
        if(souls >= COST_WATER && water < 10) {
            souls-=COST_WATER;
            water++;
        }
    }

    public void buyFuel(){
        if(souls >= COST_FUEL && fuel < 10) {
            souls-=COST_FUEL;
            fuel++;
        }
    }

    public void buyEngine(){
        int cost = COST_ENGINE;
        if(souls >= cost && !haveEngine) {
            souls-=cost;
            haveEngine = true;
            populator.addEngine( this, sliders, connectors);
        }
    }

    public int nextGearCost(){
        return numGears * numGears * numGears * COST_GEARS;
    }

    public void buyGears(){
        int cost = nextGearCost();
        if(souls >= cost && numGears < MAX_GEARS) {
            souls-=cost;
            populator.addGears(numGears, this, rotators);
            numGears++;
            populator.setGearing(numGears);
        }
    }

    @Override
    public void dispose() {
        sceneAsset.dispose();
    }
}
