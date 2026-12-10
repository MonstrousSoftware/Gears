package com.monstrous.gears.world;

import com.badlogic.gdx.math.Vector3;

public class Slider {
    public static float AMPLITUDE = 1.5f;

    public GameObject gameObject;
    public int axis;    // 0,1,2 for x, y, z (y is default)
    public float phase;
    public Vector3 startPos;

    public Slider(GameObject gameObject) {
        this.gameObject = gameObject;
        axis = 1;
        phase = 0;
        startPos = new Vector3();
        gameObject.scene.modelInstance.transform.getTranslation(startPos);
    }

//    public void update(float deltaTime) {
//        phase += 1f * deltaTime;
//        float dx = (float) Math.sin(phase) * AMPLITUDE;
//
//        gameObject.scene.modelInstance.transform.setTranslation(startPos.x, startPos.y, startPos.z+dx);
//    }

    public void setPosition(Vector3 pos){
        gameObject.scene.modelInstance.transform.setTranslation(pos);
    }

}
