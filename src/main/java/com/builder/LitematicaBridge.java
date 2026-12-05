package com.builder;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.litematica.world.WorldSchematic;
import fi.dy.masa.malilib.util.IntBoundingBox;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

/**
 * Moi truy cap vao API cua Litematica nam o day.
 * Neu Litematica doi API o ban moi, chi can sua file nay.
 */
public final class LitematicaBridge {
    private LitematicaBridge() {}

    public record Region(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, String name) {}

    /** Placement dang duoc chon trong Litematica (hoac null). */
    public static Region getSelectedRegion() {
        SchematicPlacement placement = DataManager.getSchematicPlacementManager().getSelectedSchematicPlacement();
        if (placement == null) {
            return null;
        }
        IntBoundingBox box = placement.getEclosingBox();
        if (box == null) {
            return null;
        }
        return new Region(
                coord(box, "minX"), coord(box, "minY"), coord(box, "minZ"),
                coord(box, "maxX"), coord(box, "maxY"), coord(box, "maxZ"),
                placement.getName());
    }

    /**
     * Doc toa do tu IntBoundingBox bang reflection: ban MaLiLib moi de cac truong la private
     * (ten ham co the la minX() hoac getMinX()), nen thu lan luot ham roi toi truong.
     */
    private static int coord(IntBoundingBox box, String name) {
        Class<?> c = box.getClass();
        String getter = "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        for (String m : new String[] {name, getter}) {
            try {
                var method = c.getMethod(m);
                return ((Number) method.invoke(box)).intValue();
            } catch (ReflectiveOperationException ignored) {
                // thu cach tiep theo
            }
        }
        try {
            var f = c.getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(box);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Khong doc duoc " + name + " tu IntBoundingBox", e);
        }
    }

    /** World schematic (toa do da ap dung placement). */
    public static WorldSchematic getSchematicWorld() {
        return SchematicWorldHandler.getSchematicWorld();
    }

    public static BlockState getSchematicState(WorldSchematic world, BlockPos pos) {
        return world.getBlockState(pos);
    }
}

    public static BlockState getSchematicState(WorldSchematic world, BlockPos pos) {
        return world.getBlockState(pos);
    }
}
