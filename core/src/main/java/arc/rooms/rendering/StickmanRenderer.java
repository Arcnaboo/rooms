package arc.rooms.rendering;

import arc.rooms.entity.Entity;
import arc.rooms.physics.PlatformerController;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/** Procedural stick-figure drawing for players and bots. */
public final class StickmanRenderer {
    public enum Pose {
        IDLE,
        WALK,
        JUMP,
        LADDER,
        DEAD
    }

    private StickmanRenderer() {}

    public static Pose poseFor(Entity entity) {
        if (!entity.isAlive()) return Pose.DEAD;
        PlatformerController ctrl = entity.getController();
        if (ctrl.isOnLadder()) return Pose.LADDER;
        if (!ctrl.isOnGround()) return Pose.JUMP;
        if (Math.abs(ctrl.getVelocity().x) > 0.5f) return Pose.WALK;
        return Pose.IDLE;
    }

    public static void draw(
        ShapeRenderer shapes,
        Entity entity,
        Color color,
        float animTime
    ) {
        float cx = entity.getCenterX();
        float footY = entity.getBounds().y;
        float scale = entity.getHeight();
        boolean facingRight = entity.getController().isFacingRight();
        Vector2 aim = entity.getAim();
        draw(shapes, cx, footY, scale, facingRight, aim, color, poseFor(entity), animTime, entity.isAlive());
    }

    public static void draw(
        ShapeRenderer shapes,
        float cx,
        float footY,
        float scale,
        boolean facingRight,
        Vector2 aim,
        Color color,
        Pose pose,
        float animTime,
        boolean alive
    ) {
        if (pose == Pose.DEAD) {
            shapes.begin(ShapeRenderer.ShapeType.Line);
            drawDead(shapes, cx, footY, scale, color);
            shapes.end();
            return;
        }

        float dir = facingRight ? 1f : -1f;
        float headR = scale * 0.11f;
        float headY = footY + scale * 0.84f;
        float neckY = footY + scale * 0.72f;
        float hipY = footY + scale * 0.44f;
        float shoulderY = footY + scale * 0.68f;

        float aimAngle = aim.angleRad();
        float armLen = scale * 0.32f;
        float gunX = cx + (float) Math.cos(aimAngle) * armLen;
        float gunY = shoulderY + (float) Math.sin(aimAngle) * armLen;

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(color);
        shapes.circle(cx, headY, headR);
        shapes.setColor(color.r * 0.85f, color.g * 0.85f, color.b * 0.85f, color.a);
        shapes.rect(cx - headR * 0.55f, headY - headR * 0.2f, headR * 1.1f, headR * 0.35f);
        if (alive) {
            shapes.setColor(0.2f, 0.2f, 0.22f, 0.9f);
            float recoil = scale * 0.14f;
            shapes.rect(gunX - recoil * 0.3f, gunY - recoil * 0.15f, recoil, recoil * 0.3f);
        }
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(color);

        shapes.line(cx, neckY, cx, hipY);

        float legSwing = pose == Pose.WALK ? (float) Math.sin(animTime * 10f) * 0.28f : 0f;
        if (pose == Pose.JUMP) legSwing = 0.35f;
        if (pose == Pose.LADDER) legSwing = 0.1f;

        float legLen = scale * 0.4f;
        float lhx = cx + MathUtils.sin(legSwing) * legLen * 0.5f;
        float lhy = footY;
        float rhx = cx - MathUtils.sin(legSwing) * legLen * 0.5f;
        shapes.line(cx, hipY, lhx, lhy);
        shapes.line(cx, hipY, rhx, lhy);

        float backArmSwing = pose == Pose.WALK ? (float) Math.sin(animTime * 10f + Math.PI) * 0.4f : 0.15f;
        float backX = cx - dir * (0.18f + backArmSwing) * scale * 0.35f;
        float backY = shoulderY - scale * 0.12f;
        shapes.line(cx, shoulderY, backX, backY);
        shapes.line(cx, shoulderY, gunX, gunY);
        shapes.end();
    }

    private static void drawDead(ShapeRenderer shapes, float cx, float footY, float scale, Color color) {
        shapes.setColor(color.r, color.g, color.b, color.a * 0.55f);
        float y = footY + scale * 0.2f;
        shapes.line(cx - scale * 0.35f, y, cx + scale * 0.35f, y + scale * 0.08f);
        shapes.circle(cx - scale * 0.25f, y + scale * 0.12f, scale * 0.09f);
        shapes.line(cx - scale * 0.1f, y, cx + scale * 0.3f, y + scale * 0.05f);
        shapes.line(cx, y, cx - scale * 0.2f, y - scale * 0.05f);
    }

    /** Decorative stickman for menus (waving arm). */
    public static void drawMenuPreview(ShapeRenderer shapes, float cx, float footY, float scale, float animTime) {
        draw(shapes, cx, footY, scale, true, new Vector2(0.7f, 0.35f), new Color(0.25f, 0.9f, 0.55f, 1f), Pose.IDLE, animTime, true);
        float shoulderY = footY + scale * 0.68f;
        float wave = (float) Math.sin(animTime * 4f) * scale * 0.2f;
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(0.25f, 0.9f, 0.55f, 1f);
        shapes.line(cx, shoulderY, cx - scale * 0.35f, shoulderY + scale * 0.25f + wave);
        shapes.end();
    }
}
