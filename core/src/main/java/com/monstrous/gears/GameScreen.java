package com.monstrous.gears;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.monstrous.gears.gui.GUI;
import com.monstrous.gears.world.*;
import net.mgsx.gltf.scene3d.attributes.PBRCubemapAttribute;
import net.mgsx.gltf.scene3d.attributes.PBRTextureAttribute;
import net.mgsx.gltf.scene3d.lights.DirectionalLightEx;
import net.mgsx.gltf.scene3d.scene.Scene;
import net.mgsx.gltf.scene3d.scene.SceneManager;
import net.mgsx.gltf.scene3d.scene.SceneSkybox;
import net.mgsx.gltf.scene3d.utils.IBLBuilder;

/** First screen of the application. Displayed after the application is created. */
public class GameScreen extends ScreenAdapter {
    private SceneManager sceneManager;
//    private SceneAsset sceneAsset;
//    private Scene scene;
    private PerspectiveCamera camera;
    private Cubemap diffuseCubemap;
    private Cubemap environmentCubemap;
    private Cubemap specularCubemap;
    private Texture brdfLUT;
    private float time;
    private SceneSkybox skybox;
    private DirectionalLightEx light;
    private CameraInputController camController;
    private World world;
    private Array<Rotator> rotators;
    private Array<Slider> sliders;
    private Array<ConnectingRod> connectors;
    static public final int shadowMapSize = 4096;
    public GUI gui;

    @Override
    public void show() {

        // set up world
        world = new World("models/gears.gltf");
        rotators = new Array<>();
        sliders = new Array<>();
        connectors = new Array<>();
        Populator.populate(world, rotators, sliders, connectors);
        sceneManager = new SceneManager();

        gui = new GUI(world, this);

        // setup camera
        camera = new PerspectiveCamera(60f, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        float d = 50f;
        camera.near = d / 1000f;
        camera.far = d * 4;
        sceneManager.setCamera(camera);
        camera.position.setFromSpherical(MathUtils.PI / 4, 1 * .3f).scl(10f);

        camController = new CameraInputController(camera);
        Gdx.input.setInputProcessor(camController);

        // setup light
        //light = new DirectionalLightEx();
        DirectionalLightEx light = new net.mgsx.gltf.scene3d.lights.DirectionalShadowLight(shadowMapSize, shadowMapSize)
            .setViewport(50,50,10,100);
        light.direction.set(1, -3, 1).nor();
        light.color.set(Color.WHITE);
        sceneManager.environment.add(light);

        // setup quick IBL (image based lighting)
        IBLBuilder iblBuilder = IBLBuilder.createOutdoor(light);
        environmentCubemap = iblBuilder.buildEnvMap(1024);
        diffuseCubemap = iblBuilder.buildIrradianceMap(256);
        specularCubemap = iblBuilder.buildRadianceMap(10);
        iblBuilder.dispose();

        // This texture is provided by the library, no need to have it in your assets.
        brdfLUT = new Texture(Gdx.files.classpath("net/mgsx/gltf/shaders/brdfLUT.png"));

        sceneManager.setAmbientLight(1f);
        sceneManager.environment.set(new PBRTextureAttribute(PBRTextureAttribute.BRDFLUTTexture, brdfLUT));
        sceneManager.environment.set(PBRCubemapAttribute.createSpecularEnv(specularCubemap));
        sceneManager.environment.set(PBRCubemapAttribute.createDiffuseEnv(diffuseCubemap));

        // setup skybox
        skybox = new SceneSkybox(environmentCubemap);
        sceneManager.setSkyBox(skybox);
    }

    @Override
    public void resize(int width, int height) {

        sceneManager.updateViewport(width, height);
        gui.resize(width, height);
    }


    public void refresh() {
        sceneManager.getRenderableProviders().clear();        // remove all scenes

        // add scene for each game object
        int num = world.getNumGameObjects();
        for(int i = 0; i < num; i++){
            Scene scene = world.getGameObject(i).scene;
            sceneManager.addScene(scene);
        }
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

    @Override
    public void render(float deltaTime) {
        //float deltaTime = Gdx.graphics.getDeltaTime();
        move(deltaTime);
        time += deltaTime;

        if(world.isDirty())
            refresh();

        // animate camera
        //camera.position.setFromSpherical(MathUtils.PI / 4, time * .3f).scl(10f);
//        camera.position.setFromSpherical(MathUtils.PI / 4, 1 * .3f).scl(10f);
//        camera.up.set(Vector3.Y);
//        camera.lookAt(Vector3.Zero);
//        camera.update();

        // render
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        sceneManager.update(deltaTime);
        sceneManager.render();

        gui.render(deltaTime);
    }

    @Override
    public void dispose() {
        sceneManager.dispose();
        //sceneAsset.dispose();
        environmentCubemap.dispose();
        diffuseCubemap.dispose();
        specularCubemap.dispose();
        brdfLUT.dispose();
        skybox.dispose();
        gui.dispose();
        world.dispose();

    }
}



