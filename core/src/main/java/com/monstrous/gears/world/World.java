package com.monstrous.gears.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import net.mgsx.gltf.loaders.gltf.GLTFLoader;
import net.mgsx.gltf.scene3d.scene.Scene;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

public class World implements Disposable {
    public static int MAX_GEARS = 8;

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
    private Populator populator;

    public World(String modelFileName) {
        gameObjects = new Array<>();
        sceneAsset = new GLTFLoader().load(Gdx.files.internal(modelFileName));
        for(Node node : sceneAsset.scene.model.nodes){  // print some debug info
            Gdx.app.log("Node ", node.id);
        }
        rotators = new Array<>();
        sliders = new Array<>();
        connectors = new Array<>();

        souls = 0;
        years = 0;
        water = 0;
        fuel = 0;
        timeToNextSoul = 0.5f;
        haveEngine = false;
        numGears = 0;

        populator = new Populator();
        populator.populate(this, rotators, sliders, connectors);
    }

    public boolean isDirty(){
        return isDirty;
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

    public void move(float deltaTime){
        for(Rotator r : rotators){
            r.update(deltaTime);
        }
//        for(Slider s : sliders){
//            s.update(deltaTime);
//        }
        for(ConnectingRod c : connectors){
            c.update(deltaTime);
        }
    }

    public void update( float deltaTime ) {
        //move(deltaTime);
        timeToNextSoul -= deltaTime;
        if(timeToNextSoul < 0f){
            timeToNextSoul = MathUtils.random(1f);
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

    public void buyGears(){
        int cost = COST_GEARS;
        if(souls >= cost && numGears < MAX_GEARS) {
            souls-=cost;
            numGears++;
            populator.addGears(numGears, this, rotators);
        }
    }

    @Override
    public void dispose() {
        sceneAsset.dispose();
    }
}
