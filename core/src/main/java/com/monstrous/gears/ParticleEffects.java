package com.monstrous.gears;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.attributes.BlendingAttribute;
import com.badlogic.gdx.graphics.g3d.particles.ParticleEffect;
import com.badlogic.gdx.graphics.g3d.particles.ParticleEffectLoader;
import com.badlogic.gdx.graphics.g3d.particles.ParticleShader;
import com.badlogic.gdx.graphics.g3d.particles.ParticleSystem;
import com.badlogic.gdx.graphics.g3d.particles.batches.BillboardParticleBatch;
import com.badlogic.gdx.graphics.g3d.particles.emitters.Emitter;
import com.badlogic.gdx.graphics.g3d.particles.emitters.RegularEmitter;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;


public class ParticleEffects implements Disposable {

    private ModelBatch modelBatch;
    private ParticleSystem particleSystem;
    private Array<ParticleEffect> activeEffects;
    private Array<ParticleEffect> deleteList;

    private ParticleEffect steamEffect;
    private ParticleEffect fireEffect;
    private ParticleEffect fireEffectInstance;

    private Matrix4 tmpTransform = new Matrix4();

    public ParticleEffects(Camera cam) {
        // create a particle system
        particleSystem = new ParticleSystem();

        // create a point sprite batch and add it to the particle system
        BillboardParticleBatch billboardBatch = new BillboardParticleBatch(ParticleShader.AlignMode.Screen,
            true,
            1000,
             new BlendingAttribute(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 0.3f),
            null );
        billboardBatch.setCamera(cam);
        particleSystem.add(billboardBatch);

        // load particle effect from file
        AssetManager assets = new AssetManager();
        ParticleEffectLoader.ParticleEffectLoadParameter loadParam = new ParticleEffectLoader.ParticleEffectLoadParameter(particleSystem.getBatches());
        assets.load("particle/steam.pfx", ParticleEffect.class, loadParam);
        assets.load("particle/fire.pfx", ParticleEffect.class, loadParam);
        assets.finishLoading();
        steamEffect = assets.get("particle/steam.pfx");
        fireEffect = assets.get("particle/fire.pfx");

        activeEffects = new Array<>();
        deleteList = new Array<>();

        modelBatch = new ModelBatch();
    }



    // add effect
    // we use a transform rather than only a position because some effects may need to be oriented
    // e.g. dust trail behind the player
    private void addEffect(ParticleEffect effect, Matrix4 transform) {
        // add loaded effect to particle system
        effect.setTransform(transform);
        effect.init();
        effect.start();  // optional: particle will begin playing immediately
        particleSystem.add(effect);
        activeEffects.add(effect);
    }

    public void addSteamBurst(Vector3 position) {
        // add loaded effect to particle system

        // we cannot use the originalEffect, we must make a copy each time we create new particle effect
        ParticleEffect effect = steamEffect.copy();
        effect.translate(position);
        effect.init();
        effect.start();  // optional: particle will begin playing immediately
        particleSystem.add(effect);
        activeEffects.add(effect);
    }

    public void startFire(Vector3 position) {
        // we cannot use the originalEffect, we must make a copy each time we create new particle effect
        fireEffectInstance = fireEffect.copy();
        fireEffectInstance.translate(position);
        fireEffectInstance.init();
        fireEffectInstance.start();  // optional: particle will begin playing immediately
        particleSystem.add(fireEffectInstance);
        activeEffects.add(fireEffectInstance);
    }

    public void endFire(){
        fireEffectInstance.end();
        Emitter emitter = fireEffectInstance.getControllers().first().emitter;
        if (emitter instanceof RegularEmitter) {
            RegularEmitter reg = (RegularEmitter) emitter;
            reg.setEmissionMode(RegularEmitter.EmissionMode.EnabledUntilCycleEnd);
        }
    }


    public void update( float deltaTime ) {
        particleSystem.update(deltaTime);

        // remove effects that have finished
        deleteList.clear();
        for(ParticleEffect effect : activeEffects) {
            if(effect.isComplete()) {
                //Gdx.app.debug("particle effect completed", "");
                particleSystem.remove(effect);
                effect.dispose();
                deleteList.add(effect);
            }
        }
        activeEffects.removeAll(deleteList, true);
    }


    public void render(Camera cam ) {
        modelBatch.begin(cam);
        particleSystem.begin();
        particleSystem.draw();
        particleSystem.end();
        modelBatch.render(particleSystem);
        modelBatch.end();
    }


    @Override
    public void dispose() {
        particleSystem.removeAll();
        for(ParticleEffect effect : activeEffects)
            effect.dispose();
        modelBatch.dispose();
    }
}
