package com.example.chunkfinder;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ChunkFinderClient implements ClientModInitializer {
    private static KeyMapping menuKey;
    private static final Map<BlockPos, Mark> MARKS = new LinkedHashMap<>();
    public static boolean finderEnabled = true, espEnabled = true;
    public static boolean geodes = true, ores = false, baseSignals = true, utility = true;
    public static int scanRadius = 12, sensitivity = 50;
    private static int ticks;

    private record Mark(BlockPos pos, int color) {}

    @Override public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.chunkfinder.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) client.setScreen(new FinderScreen());
            if (++ticks % 10 == 0) scan();
        });
        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> render());
    }

    private static void scan() {
        Minecraft mc = Minecraft.getInstance();
        MARKS.clear();
        if (mc.level == null || mc.player == null || (!finderEnabled && !espEnabled)) return;
        BlockPos c = mc.player.blockPosition();
        int r = Math.min(24, Math.max(4, scanRadius));
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x=-r; x<=r; x++) for (int z=-r; z<=r; z++) for (int y=-Math.min(12,r); y<=Math.min(12,r); y++) {
            p.set(c.getX()+x, c.getY()+y, c.getZ()+z);
            if (!mc.level.hasChunkAt(p)) continue;
            Block b = mc.level.getBlockState(p).getBlock();
            int color = 0; boolean found = false;
            if (espEnabled && ores) {
                if (b==Blocks.DIAMOND_ORE || b==Blocks.DEEPSLATE_DIAMOND_ORE) { color=0xFF55E7F2; found=true; }
                else if (b==Blocks.GOLD_ORE || b==Blocks.DEEPSLATE_GOLD_ORE || b==Blocks.NETHER_GOLD_ORE) { color=0xFFFFD34E; found=true; }
                else if (b==Blocks.IRON_ORE || b==Blocks.DEEPSLATE_IRON_ORE) { color=0xFFB9C4D0; found=true; }
                else if (b==Blocks.EMERALD_ORE || b==Blocks.DEEPSLATE_EMERALD_ORE) { color=0xFF55E58A; found=true; }
                else if (b==Blocks.ANCIENT_DEBRIS) { color=0xFFD58B66; found=true; }
            }
            if (!found && finderEnabled && geodes && (b==Blocks.BUDDING_AMETHYST || b==Blocks.AMETHYST_CLUSTER || b==Blocks.LARGE_AMETHYST_BUD)) {
                color=0xFFBD83FF; found=true;
            }
            if (!found && finderEnabled && baseSignals && isBaseSignal(b)) { color=0xFFFFA45B; found=true; }
            if (!found && finderEnabled && utility && isUtility(b)) { color=0xFF68D9A4; found=true; }
            if (found) MARKS.put(p.immutable(), new Mark(p.immutable(), color));
            if (MARKS.size() >= 300) return;
        }
    }

    private static boolean isBaseSignal(Block b) {
        return b==Blocks.CHEST || b==Blocks.TRAPPED_CHEST || b==Blocks.BARREL || b==Blocks.SHULKER_BOX
            || b==Blocks.WHITE_BED || b==Blocks.RED_BED || b==Blocks.OAK_DOOR || b==Blocks.IRON_DOOR
            || b==Blocks.SPRUCE_DOOR || b==Blocks.BIRCH_DOOR || b==Blocks.DARK_OAK_DOOR
            || b==Blocks.ACACIA_DOOR || b==Blocks.MANGROVE_DOOR || b==Blocks.CHERRY_DOOR
            || b==Blocks.BAMBOO_DOOR || b==Blocks.CRAFTING_TABLE || b==Blocks.FURNACE
            || b==Blocks.BLAST_FURNACE || b==Blocks.SMOKER || b==Blocks.ENCHANTING_TABLE
            || b==Blocks.ANVIL || b==Blocks.BREWING_STAND || b==Blocks.ENDER_CHEST;
    }
    private static boolean isUtility(Block b) {
        return b==Blocks.TORCH || b==Blocks.LANTERN || b==Blocks.SOUL_TORCH || b==Blocks.SOUL_LANTERN
            || b==Blocks.LADDER || b==Blocks.SCAFFOLDING || b==Blocks.CAMPFIRE;
    }

    private static void render() {
        Minecraft mc = Minecraft.getInstance();
        if (!espEnabled || mc.level==null || mc.player==null || MARKS.isEmpty()) return;
        Vec3 cam = mc.gameRenderer.getMainCamera().position();
        PoseStack pose = new PoseStack();
        pose.translate(-cam.x, -cam.y, -cam.z);
        VertexConsumer lines = mc.renderBuffers().bufferSource().getBuffer(RenderType.lines());
        double maxD = (double)scanRadius*scanRadius;
        for (Mark m : MARKS.values()) {
            BlockPos p = m.pos();
            if (mc.player.distanceToSqr(p.getX()+.5,p.getY()+.5,p.getZ()+.5)>maxD) continue;
            int c=m.color();
            LevelRenderer.renderLineBox(pose, lines, new AABB(p), ((c>>16)&255)/255f,
                ((c>>8)&255)/255f, (c&255)/255f, ((c>>>24)&255)/255f);
        }
    }
}
