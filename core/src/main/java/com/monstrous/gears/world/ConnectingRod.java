package com.monstrous.gears.world;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;

//Connecting rod
//Steel arm that converts the reciprocating motion of the piston into a rotary motion of the driving wheels.
public class ConnectingRod {
    public static float ROD_LEN = 6f;
    public static float WHEEL_RADIUS = 2f;


    public GameObject gameObject;
    public Rotator rotator;
    public Slider slider;
    public int axis;    // 0,1,2 for x, y, z (y is default)
    public float phase;
    private final Vector3 pos;
    private final Vector3 endPos;
    public final Vector3 sliderConnectionPosition;

    public ConnectingRod(GameObject gameObject, Rotator rotator, Slider slider) {
        this.gameObject = gameObject;
        this.rotator = rotator;
        this.slider = slider;
        axis = 1;
        phase = 0;
        pos = new Vector3();
        endPos = new Vector3();
        sliderConnectionPosition = new Vector3();
    }

    public void update(float deltaTime) {
        // match position and orientation to the rotator and slider
        rotator.gameObject.scene.modelInstance.transform.getTranslation(pos);

        endPos.set(-3.5f, -WHEEL_RADIUS, 0);   // offset of connecting point to rotator origin (at angle = 0)
        endPos.rotate(Vector3.X, rotator.angle);
        endPos.add(pos);

        // set connecting rod angle so that other end is always at mid-height
        float sn = MathUtils.sinDeg(rotator.angle-90);
        float cs = MathUtils.cosDeg(rotator.angle-90);
        float as = MathUtils.asinDeg( WHEEL_RADIUS * sn / ROD_LEN);
        gameObject.scene.modelInstance.transform.setToRotation(Vector3.X, -as);
        gameObject.scene.modelInstance.transform.setTranslation(endPos);

        float dz =  WHEEL_RADIUS * cs + (float)Math.sqrt( ROD_LEN * ROD_LEN - (WHEEL_RADIUS * sn)*(WHEEL_RADIUS * sn));
        sliderConnectionPosition.set(endPos);
        sliderConnectionPosition.z  = pos.z - dz;
        sliderConnectionPosition.y = pos.y;

        slider.setPosition(sliderConnectionPosition);
    }

}
