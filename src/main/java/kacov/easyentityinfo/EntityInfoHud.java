package kacov.easyentityinfo;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class EntityInfoHud {

    private static final Identifier HEART_CONTAINER =
            Identifier.of("minecraft", "hud/heart/container");
    private static final Identifier HEART_FULL =
            Identifier.of("minecraft", "hud/heart/full");
    private static final Identifier HEART_HALF =
            Identifier.of("minecraft", "hud/heart/half");

    private static final Identifier ABSORB_FULL =
            Identifier.of("easyentityinfo", "textures/gui/heart/full.png");
    private static final Identifier ABSORB_HALF =
            Identifier.of("easyentityinfo", "textures/gui/heart/half.png");

    private static final int HEART_SIZE = 9;
    private static final int HEART_SPACING = 8;
    private static final int HEARTS_PER_ROW = 10;
    private static final int ROW_SPACING = 10;

    private static final int MODEL_SIZE = 22;

    private static final long TARGET_TIMEOUT_MS = 2000;

    private static LivingEntity lastTarget = null;
    private static long lastTargetTime = 0L;

    private static float roundHealthUp(float value) {
        return (float) Math.ceil((value + 0.0001f) * 2f) / 2f;
    }

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        EasyEntityInfoConfig cfg = EasyEntityInfoConfig.INSTANCE;
        if (!cfg.enabled) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        long now = Util.getMeasuringTimeMs();

        HitResult hit = mc.crosshairTarget;
        LivingEntity currentTarget = null;

        if (hit instanceof EntityHitResult ehr &&
                ehr.getEntity() instanceof LivingEntity living) {
            currentTarget = living;
            lastTarget = living;
            lastTargetTime = now;
        }

        if (lastTarget == null) return;

        if (currentTarget == null &&
                now - lastTargetTime > TARGET_TIMEOUT_MS) {
            lastTarget = null;
            return;
        }

        LivingEntity living = lastTarget;

        int baseX = cfg.guiX >= 0
                ? cfg.guiX
                : mc.getWindow().getScaledWidth() / 2 - 90;

        int y = cfg.guiY >= 0
                ? cfg.guiY
                : mc.getWindow().getScaledHeight() / 2 + 20;

        if (cfg.showNameTag) {
            context.drawTextWithShadow(
                    mc.textRenderer,
                    living.getDisplayName(),
                    baseX + MODEL_SIZE + 6,
                    y,
                    0xFFFFFF
            );
            y += mc.textRenderer.fontHeight + 6;
        }

        if (cfg.showPlayerModel && living instanceof PlayerEntity player) {
            Quaternionf entityRot = new Quaternionf()
                    .rotateY((float) Math.toRadians(90))
                    .rotateX((float) Math.toRadians(180));

            Quaternionf cameraRot = new Quaternionf()
                    .rotateX((float) Math.toRadians(180));

            InventoryScreen.drawEntity(
                    context,
                    baseX + MODEL_SIZE / 2f,
                    y + MODEL_SIZE,
                    MODEL_SIZE,
                    new Vector3f(),
                    entityRot,
                    cameraRot,
                    player
            );
        }

        if (cfg.showItems && living instanceof PlayerEntity player) {
            ItemStack main = player.getMainHandStack();
            ItemStack off = player.getOffHandStack();

            int x = baseX + MODEL_SIZE + 6;
            context.drawItem(main, x, y);
            context.drawItemInSlot(mc.textRenderer, main, x, y);

            context.drawItem(off, x + 20, y);
            context.drawItemInSlot(mc.textRenderer, off, x + 20, y);

            y += 22;
        }

        if (!cfg.showHealth) return;

        float health = roundHealthUp(living.getHealth());
        float absorption = roundHealthUp(living.getAbsorptionAmount());

        int maxHearts = (int) Math.ceil(living.getMaxHealth() / 2f);

        int fullHearts = (int) (health / 2f);
        boolean halfHeart = (health - fullHearts * 2f) >= 1f;

        int absorbFull = (int) (absorption / 2f);
        boolean absorbHalf = (absorption - absorbFull * 2f) >= 1f;

        for (int i = 0; i < maxHearts; i++) {
            int x = baseX + MODEL_SIZE + 6 + (i % 10) * HEART_SPACING;
            int yy = y + (i / 10) * ROW_SPACING;

            context.drawGuiTexture(HEART_CONTAINER, x, yy, HEART_SIZE, HEART_SIZE);

            if (i < fullHearts) {
                context.drawGuiTexture(HEART_FULL, x, yy, HEART_SIZE, HEART_SIZE);
            } else if (i == fullHearts && halfHeart) {
                context.drawGuiTexture(HEART_HALF, x, yy, HEART_SIZE, HEART_SIZE);
            }
        }

        int offset = maxHearts;
        int absorbCount = absorbFull + (absorbHalf ? 1 : 0);

        for (int i = 0; i < absorbCount; i++) {
            int idx = offset + i;
            int x = baseX + MODEL_SIZE + 6 + (idx % 10) * HEART_SPACING;
            int yy = y + (idx / 10) * ROW_SPACING;

            context.drawTexture(
                    i < absorbFull ? ABSORB_FULL : ABSORB_HALF,
                    x, yy,
                    0, 0,
                    HEART_SIZE, HEART_SIZE,
                    HEART_SIZE, HEART_SIZE
            );
        }
    }
}
