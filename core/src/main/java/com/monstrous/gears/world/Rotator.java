package com.monstrous.gears.world;

import com.badlogic.gdx.math.Vector3;

public class Rotator {
    public GameObject gameObject;
    public float ratio;
    public float angle;
    public int axis;    // 0,1,2 for x, y, z (y is default)


    public Rotator(GameObject gameObject, float ratio) {
        this.gameObject = gameObject;
        this.ratio = ratio;
        axis = 1;
        angle = 0;
    }

    public void update(float deltaTime) {
        angle += 60f * ratio * deltaTime;
        if(axis == 0)
            gameObject.scene.modelInstance.transform.rotate(Vector3.X, 60f * ratio * deltaTime);
        else if(axis == 1)
            gameObject.scene.modelInstance.transform.rotate(Vector3.Y, 60f * ratio * deltaTime);
        else
            gameObject.scene.modelInstance.transform.rotate(Vector3.Z, 60f * ratio * deltaTime);
    }

}
