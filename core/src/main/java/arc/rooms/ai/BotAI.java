package arc.rooms.ai;

import arc.rooms.GameConfig;
import arc.rooms.collapse.CollapseSystem;
import arc.rooms.entity.Bot;
import arc.rooms.entity.Entity;
import arc.rooms.entity.EntityManager;
import arc.rooms.physics.PhysicsWorld;
import arc.rooms.rooms.Room;
import arc.rooms.rooms.RoomWorld;
import com.badlogic.gdx.math.Vector2;

public class BotAI {
    private BotState state = BotState.MOVE_TO_SAFE_ROOM;
    private float reactionTimer;
    private float jumpCooldown;
    private float aimJitter;
    private Room targetRoom;
    private Entity attackTarget;

    public void update(Bot bot, EntityManager entities, RoomWorld world, CollapseSystem collapse, PhysicsWorld physics, float delta) {
        if (!bot.isAlive()) return;

        bot.updateWeapon(delta);
        reactionTimer = Math.max(0f, reactionTimer - delta);
        jumpCooldown = Math.max(0f, jumpCooldown - delta);

        Entity visible = findVisibleEnemy(bot, entities);
        if (state == BotState.MOVE_TO_SAFE_ROOM && visible != null) {
            state = BotState.ATTACK;
            attackTarget = visible;
            reactionTimer = GameConfig.BOT_REACTION_DELAY;
        } else if (state == BotState.ATTACK) {
            if (attackTarget == null || !attackTarget.isAlive() || !canSee(bot, attackTarget)) {
                state = BotState.MOVE_TO_SAFE_ROOM;
                attackTarget = null;
            }
        }

        float moveX = 0f;
        float ladder = 0f;
        boolean jump = false;

        if (state == BotState.ATTACK && attackTarget != null) {
            moveX = 0f;
            Vector2 toTarget = new Vector2(
                attackTarget.getCenterX() - bot.getCenterX(),
                attackTarget.getCenterY() - bot.getCenterY()
            );
            bot.setAim(toTarget);
            if (reactionTimer <= 0f && bot.getWeapon().isReady()) {
                aimJitter = (float) (Math.random() * 2 - 1) * GameConfig.BOT_AIM_ERROR;
                Vector2 jittered = new Vector2(toTarget).rotateRad(aimJitter);
                bot.setAim(jittered);
                bot.tryShoot(entities, physics);
            }
        } else {
            if (targetRoom == null || collapse.isDeadly(targetRoom)) {
                targetRoom = world.safestRoomAfterCollapse(collapse.getCollapsedRing());
            }
            float dx = targetRoom.getCenterX() - bot.getCenterX();
            moveX = Math.signum(dx);
            if (Math.abs(dx) < 1.5f) {
                moveX = 0f;
            }
            bot.setAim(new Vector2(moveX != 0 ? moveX : bot.getController().isFacingRight() ? 1f : -1f, 0f));

            if (jumpCooldown <= 0f && bot.getController().isOnGround() && Math.random() > GameConfig.BOT_JUMP_FAIL_CHANCE) {
                if (needsJump(bot, targetRoom)) {
                    jump = true;
                    jumpCooldown = 0.8f;
                }
            }
            if (bot.getController().isOnLadder()) {
                float dy = targetRoom.getCenterY() - bot.getCenterY();
                ladder = Math.signum(dy);
            }
        }

        bot.updateMovement(physics, delta, moveX, jump, ladder);
    }

    private boolean needsJump(Bot bot, Room target) {
        return bot.getCenterY() < target.getCenterY() - 2f && Math.random() < 0.35f;
    }

    private Entity findVisibleEnemy(Bot bot, EntityManager entities) {
        for (Entity other : entities.getEntities()) {
            if (other == bot || !other.isAlive()) continue;
            if (canSee(bot, other)) return other;
        }
        return null;
    }

    private boolean canSee(Bot bot, Entity other) {
        float dx = other.getCenterX() - bot.getCenterX();
        float dy = other.getCenterY() - bot.getCenterY();
        return dx * dx + dy * dy <= GameConfig.BOT_VIEW_RANGE * GameConfig.BOT_VIEW_RANGE;
    }
}
