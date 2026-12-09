package com.monstrous.gears;

import com.badlogic.gdx.math.Vector3;

//Connecting rod
//Steel arm that converts the reciprocating motion of the piston into a rotary motion of the driving wheels.
public class ConnectingRod {


    public GameObject gameObject;
    public Rotator rotator;
    public Slider slider;
    public int axis;    // 0,1,2 for x, y, z (y is default)
    public float phase;
    public Vector3 pos;

    public ConnectingRod(GameObject gameObject, Rotator rotator, Slider slider) {
        this.gameObject = gameObject;
        this.rotator = rotator;
        this.slider = slider;
        axis = 1;
        phase = 0;
        pos = new Vector3();

    }

    public void update(float deltaTime) {
        //rotator.gameObject.scene.modelInstance.transform.getTranslation(pos);

        pos.set(-3.5f, 3.5f, 2);
        pos.rotate(Vector3.X, rotator.angle);
        gameObject.scene.modelInstance.transform.setTranslation(pos);
    }

}
