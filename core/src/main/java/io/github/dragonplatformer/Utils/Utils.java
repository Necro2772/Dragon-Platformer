package io.github.dragonplatformer.Utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.ParticleEmitter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;

public class Utils {
    private static final ShapeRenderer debugRenderer = new ShapeRenderer();

    public static void drawLine(Vector2 start, Vector2 end, int lineWidth, Color color, Matrix4 projectionMatrix) {
        Gdx.gl.glLineWidth(lineWidth);
        debugRenderer.setProjectionMatrix(projectionMatrix);
        debugRenderer.begin(ShapeRenderer.ShapeType.Line);
        debugRenderer.setColor(color);
        debugRenderer.line(start, end);
        debugRenderer.end();
        Gdx.gl.glLineWidth(1);
    }

    /**
     * Rotates the given particle effect, resets it, and rescales it.
     */
    public static void rotateParticleEffect(ParticleEffect effect, float rotDeg, float scale) {
        for (ParticleEmitter emitter : effect.getEmitters()) {
            if (emitter.getSpawnShape().getShape() == ParticleEmitter.SpawnShape.line) {
                Vector2 spawnVecHighMin = new Vector2(emitter.getSpawnWidth().getHighMin(), emitter.getSpawnHeight().getHighMin());
                Vector2 spawnVecHighMax = new Vector2(emitter.getSpawnWidth().getHighMax(), emitter.getSpawnHeight().getHighMax());
                Vector2 spawnVecLowMin = new Vector2(emitter.getSpawnWidth().getLowMin(), emitter.getSpawnHeight().getLowMin());
                Vector2 spawnVecLowMax = new Vector2(emitter.getSpawnWidth().getLowMax(), emitter.getSpawnHeight().getLowMax());
                spawnVecHighMin.setAngleDeg(rotDeg + 180);
                spawnVecHighMax.setAngleDeg(rotDeg + 180);
                spawnVecLowMin.setAngleDeg(rotDeg + 180);
                spawnVecLowMax.setAngleDeg(rotDeg + 180);
                emitter.getSpawnWidth().setHigh(spawnVecHighMin.x, spawnVecHighMax.x);
                emitter.getSpawnHeight().setHigh(spawnVecHighMin.y, spawnVecHighMax.y);
                emitter.getSpawnWidth().setLow(spawnVecLowMin.x, spawnVecLowMax.x);
                emitter.getSpawnHeight().setLow(spawnVecLowMin.y, spawnVecLowMax.y);
            }
            Vector2 offsetVecMin = new Vector2(emitter.getXOffsetValue().getLowMin(), emitter.getYOffsetValue().getLowMin());
            Vector2 offsetVecMax = new Vector2(emitter.getXOffsetValue().getLowMax(), emitter.getYOffsetValue().getLowMax());
            offsetVecMin.setAngleDeg(offsetVecMin.angleDeg() + rotDeg);
            offsetVecMax.setAngleDeg(offsetVecMax.angleDeg() + rotDeg);
            emitter.getXOffsetValue().setLow(offsetVecMin.x, offsetVecMax.x);
            emitter.getYOffsetValue().setLow(offsetVecMin.y, offsetVecMax.y);

            emitter.getAngle().setLow(rotDeg);
        }
        effect.reset();
        effect.scaleEffect(scale);
    }
}
