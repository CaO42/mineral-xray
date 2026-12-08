package com.mineralxray.mineralxray.client;

import com.mineralxray.mineralxray.MineralXRay;
import com.mineralxray.mineralxray.MineralXRayConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Scans nearby whitelisted ores (section-wise) and draws a cached see-through overlay.
 * <p>
 * When transparent-terrain mode is on, the chunk mesh is used instead (GREATER overlay
 * needs terrain depth).
 */
public final class OreXRayRenderer {
    /** Rebuild painter's sort when the camera moves this far from the last sort origin. */
    private static final double SORT_REBUILD_DISTANCE = 8.0;
    private static final double SORT_REBUILD_DISTANCE_SQR = SORT_REBUILD_DISTANCE * SORT_REBUILD_DISTANCE;

    private static final List<BlockPos> CACHED_ORES = new ArrayList<>();
    private static long oreFingerprint = 0L;
    private static int ticksUntilRescan = 0;
    private static final RandomSource RANDOM = RandomSource.create();

    private static final ByteBufferBuilder BYTE_BUFFER = new ByteBufferBuilder(XRayRenderTypes.ORE_XRAY.bufferSize());
    private static VertexBuffer vertexBuffer;
    private static MeshData.SortState sortState;
    private static boolean meshValid = false;
    private static BlockPos meshOrigin = BlockPos.ZERO;
    private static Vec3 sortCameraPos = Vec3.ZERO;

    private static VertexBuffer vertexBuffer() {
        if (vertexBuffer == null) {
            vertexBuffer = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
        }
        return vertexBuffer;
    }

    private OreXRayRenderer() {}

    public static void clearCache() {
        CACHED_ORES.clear();
        oreFingerprint = 0L;
        ticksUntilRescan = 0;
        invalidateMesh();
    }

    /**
     * Reload-aware refresh used after an in-game whitelist edit: rescan and rebuild
     * the overlay mesh immediately so other ores never vanish for a frame.
     */
    public static void refreshAfterWhitelistChange(Minecraft mc) {
        if (!XRayState.isOreXRayEnabled() || XRayState.isTransparentTerrainEnabled()) {
            return;
        }
        if (mc.player == null || mc.level == null) {
            return;
        }
        rescan(mc);
        ticksUntilRescan = MineralXRayConfig.RESCAN_INTERVAL_TICKS.get();
        if (!meshValid) {
            rebuildMesh(mc, mc.gameRenderer.getMainCamera().getPosition());
        }
    }

    private static void invalidateMesh() {
        meshValid = false;
        sortState = null;
        BYTE_BUFFER.clear();
    }

    public static void clientTick(Minecraft mc) {
        if (!XRayState.isOreXRayEnabled() || mc.player == null || mc.level == null) {
            return;
        }
        if (XRayState.isTransparentTerrainEnabled()) {
            return;
        }
        if (ticksUntilRescan > 0) {
            ticksUntilRescan--;
            return;
        }
        rescan(mc);
        ticksUntilRescan = MineralXRayConfig.RESCAN_INTERVAL_TICKS.get();
    }

    private static void rescan(Minecraft mc) {
        Level level = mc.level;
        BlockPos origin = mc.player.blockPosition();
        int radius = MineralXRayConfig.SCAN_RADIUS.get();
        List<BlockPos> found = new ArrayList<>();

        int minSX = SectionPos.blockToSectionCoord(origin.getX() - radius);
        int maxSX = SectionPos.blockToSectionCoord(origin.getX() + radius);
        int minSY = Math.max(level.getMinSection(), SectionPos.blockToSectionCoord(origin.getY() - radius));
        int maxSY = Math.min(level.getMaxSection() - 1, SectionPos.blockToSectionCoord(origin.getY() + radius));
        int minSZ = SectionPos.blockToSectionCoord(origin.getZ() - radius);
        int maxSZ = SectionPos.blockToSectionCoord(origin.getZ() + radius);

        int minBlockX = origin.getX() - radius;
        int maxBlockX = origin.getX() + radius;
        int minBlockY = origin.getY() - radius;
        int maxBlockY = origin.getY() + radius;
        int minBlockZ = origin.getZ() - radius;
        int maxBlockZ = origin.getZ() + radius;

        for (int sx = minSX; sx <= maxSX; sx++) {
            for (int sz = minSZ; sz <= maxSZ; sz++) {
                ChunkAccess chunk = level.getChunk(sx, sz, ChunkStatus.FULL, false);
                if (chunk == null) {
                    continue;
                }
                for (int sy = minSY; sy <= maxSY; sy++) {
                    int sectionIndex = chunk.getSectionIndexFromSectionY(sy);
                    if (sectionIndex < 0 || sectionIndex >= chunk.getSectionsCount()) {
                        continue;
                    }
                    LevelChunkSection section = chunk.getSection(sectionIndex);
                    if (!OreWhitelist.sectionMayContainOres(section)) {
                        continue;
                    }

                    int sectionMinX = SectionPos.sectionToBlockCoord(sx);
                    int sectionMinY = SectionPos.sectionToBlockCoord(sy);
                    int sectionMinZ = SectionPos.sectionToBlockCoord(sz);

                    int x0 = Math.max(sectionMinX, minBlockX);
                    int x1 = Math.min(sectionMinX + 15, maxBlockX);
                    int y0 = Math.max(sectionMinY, minBlockY);
                    int y1 = Math.min(sectionMinY + 15, maxBlockY);
                    int z0 = Math.max(sectionMinZ, minBlockZ);
                    int z1 = Math.min(sectionMinZ + 15, maxBlockZ);

                    for (int x = x0; x <= x1; x++) {
                        int lx = x - sectionMinX;
                        for (int y = y0; y <= y1; y++) {
                            int ly = y - sectionMinY;
                            for (int z = z0; z <= z1; z++) {
                                int lz = z - sectionMinZ;
                                BlockState state = section.getBlockState(lx, ly, lz);
                                if (!state.isAir() && OreWhitelist.containsBlock(state.getBlock())) {
                                    found.add(new BlockPos(x, y, z));
                                }
                            }
                        }
                    }
                }
            }
        }

        long fingerprint = fingerprint(found);
        if (fingerprint != oreFingerprint) {
            CACHED_ORES.clear();
            CACHED_ORES.addAll(found);
            oreFingerprint = fingerprint;
            invalidateMesh();
        }
    }

    private static long fingerprint(List<BlockPos> ores) {
        long h = ores.size();
        for (BlockPos p : ores) {
            h = 31L * h + BlockPos.asLong(p.getX(), p.getY(), p.getZ());
        }
        return h;
    }

    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (!XRayState.isOreXRayEnabled()) {
            return;
        }
        if (XRayState.isTransparentTerrainEnabled()) {
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || CACHED_ORES.isEmpty()) {
            return;
        }

        Vec3 camera = event.getCamera().getPosition();
        if (!meshValid || camera.distanceToSqr(sortCameraPos) > SORT_REBUILD_DISTANCE_SQR) {
            rebuildMesh(mc, camera);
        }
        if (!meshValid) {
            return;
        }

        drawMesh(event, camera);
    }

    private static void rebuildMesh(Minecraft mc, Vec3 camera) {
        Level level = mc.level;
        BlockRenderDispatcher dispatcher = mc.getBlockRenderer();
        ModelBlockRenderer modelRenderer = dispatcher.getModelRenderer();
        RenderType renderType = XRayRenderTypes.ORE_XRAY;

        meshOrigin = BlockPos.containing(camera);
        sortCameraPos = camera;

        List<BlockPos> sorted = new ArrayList<>(CACHED_ORES);
        // Far → near for painter's algorithm (no depth writes on ORE_XRAY).
        sorted.sort(Comparator.comparingDouble((BlockPos pos) -> -pos.distToCenterSqr(camera)));

        BYTE_BUFFER.clear();
        BufferBuilder builder = new BufferBuilder(BYTE_BUFFER, renderType.mode(), renderType.format());

        final float inset = 1.0f / 2000.0f;
        final float scale = 1.0f - (1.0f / 1000.0f);
        PoseStack poseStack = new PoseStack();

        for (BlockPos pos : sorted) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || !OreWhitelist.containsBlock(state.getBlock())) {
                continue;
            }
            BakedModel model = dispatcher.getBlockModel(state);
            poseStack.pushPose();
            poseStack.translate(
                    pos.getX() - meshOrigin.getX(),
                    pos.getY() - meshOrigin.getY(),
                    pos.getZ() - meshOrigin.getZ()
            );
            poseStack.translate(inset, inset, inset);
            poseStack.scale(scale, scale, scale);

            BlockPos fakePos = pos.above(255);
            try {
                for (RenderType type : model.getRenderTypes(state, RANDOM, ModelData.EMPTY)) {
                    modelRenderer.tesselateBlock(
                            level,
                            model,
                            state,
                            fakePos,
                            poseStack,
                            builder,
                            false,
                            RANDOM,
                            state.getSeed(pos),
                            OverlayTexture.NO_OVERLAY,
                            model.getModelData(level, pos, state, ModelData.EMPTY),
                            type
                    );
                }
            } catch (Exception ignored) {
                // Broken / dynamic models must not crash the render pipeline.
            }
            poseStack.popPose();
        }

        MeshData meshData = builder.build();
        if (meshData == null) {
            meshValid = false;
            return;
        }

        try {
            Vec3 subtracted = camera.subtract(meshOrigin.getX(), meshOrigin.getY(), meshOrigin.getZ());
            Vector3f sortPos = new Vector3f((float) subtracted.x, (float) subtracted.y, (float) subtracted.z);
            sortState = meshData.sortQuads(BYTE_BUFFER, VertexSorting.byDistance(sortPos));
            vertexBuffer().bind();
            vertexBuffer().upload(meshData);
            VertexBuffer.unbind();
            meshValid = true;
        } catch (Exception e) {
            MineralXRay.LOGGER.warn("Failed to build ore x-ray mesh", e);
            meshValid = false;
            try {
                meshData.close();
            } catch (Exception ignored) {
            }
        }
    }

    private static void drawMesh(RenderLevelStageEvent event, Vec3 camera) {
        if (vertexBuffer().getFormat() == null) {
            return;
        }

        RenderType renderType = XRayRenderTypes.ORE_XRAY;
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.mulPose(event.getModelViewMatrix());
        poseStack.translate(
                meshOrigin.getX() - camera.x,
                meshOrigin.getY() - camera.y,
                meshOrigin.getZ() - camera.z
        );

        try {
            renderType.setupRenderState();
            ShaderInstance shader = RenderSystem.getShader();
            if (shader != null) {
                vertexBuffer().bind();
                vertexBuffer().drawWithShader(
                        poseStack.last().pose(),
                        new Matrix4f(event.getProjectionMatrix()),
                        shader
                );
                VertexBuffer.unbind();
            }
            renderType.clearRenderState();
        } catch (Exception e) {
            MineralXRay.LOGGER.debug("Ore x-ray draw failed", e);
        }

        poseStack.popPose();
    }
}
