package dev.bipedcats;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Cat;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class CatModel {
    private static final Material FUR = Material.ORANGE_TERRACOTTA;
    private static final Material DARK = Material.BROWN_TERRACOTTA;
    private static final Material CREAM = Material.WHITE_TERRACOTTA;
    private static final Material EYE = Material.BLACK_CONCRETE;
    private static final Material PINK = Material.PINK_TERRACOTTA;

    // +Z faces forward. Animated parts rotate around the top of each limb.
    private static final Part[] PARTS = {
        new Part(FUR, 0, .33f, 0, .29f, .33f, .22f, 0),
        new Part(CREAM, 0, .36f, .102f, .17f, .23f, .035f, 0),
        new Part(FUR, 0, .64f, .03f, .37f, .29f, .29f, 0),
        new Part(FUR, -.126f, .91f, .03f, .10f, .11f, .10f, 0),
        new Part(FUR, .126f, .91f, .03f, .10f, .11f, .10f, 0),
        new Part(PINK, -.126f, .92f, .081f, .06f, .074f, .014f, 0),
        new Part(PINK, .126f, .92f, .081f, .06f, .074f, .014f, 0),
        new Part(EYE, -.092f, .783f, .177f, .049f, .053f, .014f, 0),
        new Part(EYE, .092f, .783f, .177f, .049f, .053f, .014f, 0),
        new Part(CREAM, 0, .68f, .177f, .17f, .082f, .056f, 0),
        new Part(PINK, 0, .727f, .207f, .055f, .035f, .02f, 0),
        new Part(FUR, -.195f, .42f, 0, .09f, .19f, .095f, -1),
        new Part(FUR, .195f, .42f, 0, .09f, .19f, .095f, 1),
        new Part(DARK, -.077f, 0, .018f, .115f, .34f, .13f, 2),
        new Part(DARK, .077f, 0, .018f, .115f, .34f, .13f, -2),
        new Part(DARK, 0, .30f, -.215f, .085f, .085f, .28f, 0),
        new Part(FUR, 0, .37f, -.325f, .08f, .20f, .08f, 0)
    };

    private final Cat cat;
    private final BlockDisplay[] displays = new BlockDisplay[PARTS.length];
    private Location lastLocation;
    private double phase;
    private float lastStride;
    private float lastScale;
    private boolean lastSitting;

    CatModel(Cat cat) {
        this.cat = cat;
        update(cat.getLocation());
    }

    Cat cat() {
        return cat;
    }

    void update(Location location) {
        location.setYaw(cat.getBodyYaw());
        location.setPitch(0);
        double distance = lastLocation == null || lastLocation.getWorld() != location.getWorld()
                ? 0 : Math.hypot(location.getX() - lastLocation.getX(),
                                 location.getZ() - lastLocation.getZ());
        phase = (phase + Math.min(distance, .6) * 12) % (Math.PI * 2);
        boolean sitting = cat.isSitting();
        float stride = distance > .01 && !sitting ? (float) Math.sin(phase) : 0;
        float scale = cat.isAdult() ? 1 : .62f;

        boolean poseChanged = stride != lastStride || scale != lastScale || sitting != lastSitting;
        for (int index = 0; index < PARTS.length; index++) {
            Part part = PARTS[index];
            BlockDisplay display = displays[index];
            if (display == null || !display.isValid() || display.getWorld() != location.getWorld()) {
                if (display != null) {
                    display.remove();
                }
                displays[index] = location.getWorld().spawn(location, BlockDisplay.class, entity -> {
                    entity.setPersistent(false);
                    entity.setBlock(part.material().createBlockData());
                    entity.setTeleportDuration(2);
                    entity.setInterpolationDuration(2);
                    entity.setTransformation(part.pose(stride, scale, sitting));
                });
                continue;
            }
            if (!location.equals(lastLocation)) {
                display.teleport(location);
            }
            if (poseChanged) {
                display.setInterpolationDelay(0);
                display.setTransformation(part.pose(stride, scale, sitting));
            }
        }
        if (!cat.isInvisible()) {
            cat.setInvisible(true);
        }
        lastLocation = location;
        lastStride = stride;
        lastScale = scale;
        lastSitting = sitting;
    }

    void remove() {
        cat.setInvisible(false);
        for (BlockDisplay display : displays) {
            if (display != null) {
                display.remove();
            }
        }
    }

    private record Part(Material material, float x, float y, float z,
                        float width, float height, float depth, int swing) {
        Transformation pose(float stride, float scale, boolean sitting) {
            float offset = sitting ? -.14f : 0;
            Quaternionf rotation = new Quaternionf().rotationX(stride * swing * .3f);
            Vector3f corner = rotation.transform(new Vector3f(-width / 2, -height, -depth / 2));
            corner.add(x, y + height + offset, z).mul(scale);
            if (sitting && Math.abs(swing) == 2) {
                corner.y = 0;
                return new Transformation(corner, rotation,
                        new Vector3f(width, height + offset, depth).mul(scale), new Quaternionf());
            }
            return new Transformation(corner, rotation,
                    new Vector3f(width, height, depth).mul(scale), new Quaternionf());
        }
    }
}
