package com.monstrous.gears.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g3d.shaders.DepthShader;
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.monstrous.gears.Main;
import com.monstrous.gears.ParticleEffects;
import com.monstrous.gears.gui.GUI;
import com.monstrous.gears.world.*;
import net.mgsx.gltf.scene3d.attributes.PBRCubemapAttribute;
import net.mgsx.gltf.scene3d.attributes.PBRFloatAttribute;
import net.mgsx.gltf.scene3d.attributes.PBRTextureAttribute;
import net.mgsx.gltf.scene3d.lights.DirectionalLightEx;
import net.mgsx.gltf.scene3d.scene.Scene;
import net.mgsx.gltf.scene3d.scene.SceneManager;
import net.mgsx.gltf.scene3d.scene.SceneSkybox;
import net.mgsx.gltf.scene3d.shaders.PBRDepthShaderProvider;
import net.mgsx.gltf.scene3d.shaders.PBRShaderConfig;
import net.mgsx.gltf.scene3d.shaders.PBRShaderProvider;
import net.mgsx.gltf.scene3d.utils.EnvironmentUtil;
import net.mgsx.gltf.scene3d.utils.IBLBuilder;

/** First screen of the application. Displayed after the application is created. */
public class GameScreen extends ScreenAdapter {
    private SceneManager sceneManager;
    private PerspectiveCamera camera;
    private Cubemap diffuseCubemap;
    private Cubemap environmentCubemap;
    private Cubemap specularCubemap;
    private Cubemap skyboxCubemap;
    private Texture brdfLUT;
    private float time;
    private SceneSkybox skybox;
    private DirectionalLightEx light;
    private CameraInputController camController;
    private World world;
    private Music music;
    private ParticleEffects particleEffects;
    private int steamRevolution;
    private Vector3 steamPosition;
    private Vector3 firePosition;
    private boolean fireBurning;
    private Music narration;
    private Music steamHiss;
    private Music fireSound;
    private Music gearSound;
    private Music gearStart;
    private Music gearEnd;
    private boolean playingGearSound;
    private boolean gameFinished;


    static public final int shadowMapSize = 4096;
    public GUI gui;

    @Override
    public void show() {

        // set up world
        world = new World("models/gears.gltf");

        PBRShaderConfig colorConfig = new PBRShaderConfig();

        colorConfig.numDirectionalLights = 1;
        colorConfig.numPointLights = 0;
        colorConfig.numSpotLights = 0;
        colorConfig.numBones = 0;

        DepthShader.Config depthConfig= new DepthShader.Config();
        depthConfig.numBones = 0;

        sceneManager = new SceneManager(
            new PBRShaderProvider(colorConfig),
            new PBRDepthShaderProvider(depthConfig)
        );

        //sceneManager = new SceneManager();

        gui = new GUI(world, this);

        // setup camera
        camera = new PerspectiveCamera(60f, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        float d = 250f;
        camera.near = 1f;
        camera.far = d * 4;
        sceneManager.setCamera(camera);
        camera.position.setFromSpherical(MathUtils.PI / 4, 1 * .3f).scl(10f);


        InputMultiplexer im = new InputMultiplexer();
        camController = new CameraInputController(camera);
        im.addProcessor(gui.stage);
        im.addProcessor(camController);
        Gdx.input.setInputProcessor(im);

        // setup light
        //light = new DirectionalLightEx();
        DirectionalLightEx light = new net.mgsx.gltf.scene3d.lights.DirectionalShadowLight(shadowMapSize, shadowMapSize)
            .setViewport(50,50,10,100);
        light.direction.set(0, -1, -3).nor();
        light.intensity = 5f;
        sceneManager.environment.add(light);
        sceneManager.environment.set(new PBRFloatAttribute(PBRFloatAttribute.ShadowBias, 1.0f / 256.0f));


        // setup quick IBL (image based lighting)
        IBLBuilder iblBuilder = IBLBuilder.createOutdoor(light);
//        environmentCubemap = EnvironmentUtil.createCubemap(new InternalFileHandleResolver(),
//            "textures/environment/environment_", ".png", EnvironmentUtil.FACE_NAMES_NEG_POS);
        skyboxCubemap = EnvironmentUtil.createCubemap(new InternalFileHandleResolver(),
            "skybox/26-07-17-18-42-51_", ".jpg", EnvironmentUtil.FACE_NAMES_FULL);

        environmentCubemap = iblBuilder.buildEnvMap(1024);
        diffuseCubemap = iblBuilder.buildIrradianceMap(256);
        specularCubemap = iblBuilder.buildRadianceMap(10);
        iblBuilder.dispose();

        // This texture is provided by the library, no need to have it in your assets.
        brdfLUT = new Texture(Gdx.files.classpath("net/mgsx/gltf/shaders/brdfLUT.png"));

        sceneManager.setAmbientLight(0.2f);
        sceneManager.environment.set(new PBRTextureAttribute(PBRTextureAttribute.BRDFLUTTexture, brdfLUT));
        sceneManager.environment.set(PBRCubemapAttribute.createSpecularEnv(specularCubemap));
        sceneManager.environment.set(PBRCubemapAttribute.createDiffuseEnv(diffuseCubemap));

//        sceneManager.environment.set(new ColorAttribute(ColorAttribute.Fog, Color.LIGHT_GRAY));
//        sceneManager.environment.set(new FogAttribute(FogAttribute.FogEquation).set(2, 400, 2.0f));



        // setup skybox
        skybox = new SceneSkybox(skyboxCubemap);
        sceneManager.setSkyBox(skybox);

        music = Gdx.audio.newMusic(Gdx.files.internal("sound/dkfilms-a-place-without-its-soul-267063.mp3"));
        music.setLooping(true);
        music.setVolume(0.6f);
        music.play();

        particleEffects = new ParticleEffects(camera);
        steamRevolution = 0;
        steamPosition = new Vector3(-3.5f, 7f, -15f);

        firePosition = new Vector3(-3.5f,1,-12.5f);
        fireBurning = false;

        gameFinished = false;

        steamHiss = Gdx.audio.newMusic(Gdx.files.internal("sound/dragon-studio-steam-hissing-386157.mp3"));
        fireSound = Gdx.audio.newMusic(Gdx.files.internal("sound/maxhammarback-fire-sound-efftect-21991.mp3"));
        fireSound.setLooping(true);
        gearSound = Gdx.audio.newMusic(Gdx.files.internal("sound/gears.mp3"));
        gearSound.setLooping(true);
        gearSound.setVolume(0.5f);
        gearStart = Gdx.audio.newMusic(Gdx.files.internal("sound/gearsStart.mp3"));
        gearEnd = Gdx.audio.newMusic(Gdx.files.internal("sound/gearsEnd.mp3"));
        gearStart.setVolume(0.5f);
        gearEnd.setVolume(0.5f);
        playingGearSound = false;
    }

    @Override
    public void resize(int width, int height) {

        sceneManager.updateViewport(width, height);
        gui.resize(width, height);
    }


    public void refresh() {
        System.out.println("refresh scenes");
        sceneManager.getRenderableProviders().clear();        // remove all scenes

        // add scene for each game object
        int num = world.getNumGameObjects();
        for(int i = 0; i < num; i++){
            Scene scene = world.getGameObject(i).scene;
            sceneManager.addScene(scene);
        }
        world.setClean();
    }



    @Override
    public void render(float deltaTime) {

        world.update(deltaTime);
        if(world.haveEngine) {
            if ((int)world.populator.crankRotator.revolutions != steamRevolution) {
                steamRevolution = (int)world.populator.crankRotator.revolutions;
                particleEffects.addSteamBurst(steamPosition);
                steamHiss.play();
            }
            if(!fireBurning && world.fuel > 0.8f ) {
                System.out.println("Start the fire");
                particleEffects.startFire(firePosition);
                fireBurning = true;
                fireSound.play();
            }
            if(fireBurning && world.fuel <= 0.5f){
                System.out.println("Stop the fire");
                particleEffects.endFire();
                fireBurning = false;
                fireSound.stop();
            }

        }
        if(!gameFinished && world.years >= 1000f){
            narration = Gdx.audio.newMusic(Gdx.files.internal("sound/outro.mp3"));
            narration.play();
            gameFinished = true;
        }
        if(!playingGearSound && world.gearsRotating){
            playingGearSound = true;
            //gearStart.play();
            gearSound.play();
        }
        if(playingGearSound && !world.gearsRotating){
            playingGearSound = false;
            gearSound.stop();
            gearEnd.play();
        }

        particleEffects.update(deltaTime);
        //move(deltaTime);
        time += deltaTime;

        if(world.isDirty())
            refresh();

        // animate camera
        if(!Main.DEBUG || gameFinished) {
            float cameraDistance = 20f + world.years / 50f;
            float polarAngle = MathUtils.PI / 3;
            if (world.years > 1000) {
                float alpha = Math.min((world.years - 1000) / 300f, 1.0f);
                polarAngle = Math.max((MathUtils.PI / 3) * (1f - alpha), 0.1f);
                cameraDistance = 40f + 260f * alpha;
            }
            float azimuth = (2f + 0.1f * world.gameTime) * MathUtils.PI / 4;
            camera.position.setFromSpherical(azimuth, polarAngle).scl(cameraDistance);
            float y = camera.position.z;
            camera.position.z = camera.position.y;
            camera.position.y = y;
            camera.up.set(Vector3.Y);
            camera.lookAt(Vector3.Zero);
            camera.update();
        }

        // render
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        sceneManager.update(deltaTime);
        sceneManager.render();

        particleEffects.render(camera);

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
        music.dispose();
        particleEffects.dispose();
        if(narration != null) {
            narration.stop();
            narration.dispose();
        }
        steamHiss.dispose();
        fireSound.dispose();

    }
}



