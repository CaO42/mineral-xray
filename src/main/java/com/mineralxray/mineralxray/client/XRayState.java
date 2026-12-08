package com.mineralxray.mineralxray.client;

/**
 * Runtime toggle state for client-side x-ray features.
 */
public final class XRayState {
    private static boolean oreXRayEnabled = false;
    private static boolean transparentTerrainEnabled = false;
    private static boolean needsChunkRebuild = false;

    private XRayState() {}

    public static boolean isOreXRayEnabled() {
        return oreXRayEnabled;
    }

    public static boolean isTransparentTerrainEnabled() {
        return transparentTerrainEnabled;
    }

    /** H+X: flat unshaded fullbright ore meshes. */
    public static boolean isFlatFullbrightOreMode() {
        return transparentTerrainEnabled && oreXRayEnabled;
    }

    public static boolean toggleOreXRay() {
        oreXRayEnabled = !oreXRayEnabled;
        if (!oreXRayEnabled) {
            OreXRayRenderer.clearCache();
        }
        // H+X changes AO/shade meshing — rebuild when transparent terrain is on.
        if (transparentTerrainEnabled) {
            needsChunkRebuild = true;
        }
        return oreXRayEnabled;
    }

    public static boolean toggleTransparentTerrain() {
        transparentTerrainEnabled = !transparentTerrainEnabled;
        needsChunkRebuild = true;
        return transparentTerrainEnabled;
    }

    public static void setTransparentTerrainEnabled(boolean enabled) {
        if (transparentTerrainEnabled != enabled) {
            transparentTerrainEnabled = enabled;
            needsChunkRebuild = true;
        }
    }

    public static void requestChunkRebuild() {
        needsChunkRebuild = true;
    }

    public static boolean consumeChunkRebuildRequest() {
        if (!needsChunkRebuild) {
            return false;
        }
        needsChunkRebuild = false;
        return true;
    }
}
