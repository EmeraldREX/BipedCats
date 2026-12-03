package dev.bipedcats;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Cat;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class CatModel {
    private static final Material FUR = Material.ORANGE_CONCRETE;
    private static final Material STRIPE = Material.ORANGE_TERRACOTTA;
    private static final Material CREAM = Material.WHITE_CONCRETE;
    private static final Material IRIS = Material.LIME_CONCRETE;
    private static final Material PUPIL = Material.BLACK_CONCRETE;
    private static final Material PINK = Material.PINK_CONCRETE;

    // +Z faces forward. Animated parts rotate around the top of each limb.
    private static final Part[] PARTS = {
        // Slender torso, chest and broad feline head.
        new Part(FUR, 0, .32f, 0, .25f, .33f, .19f, 0),
        new Part(CREAM, 0, .37f, .095f, .14f, .21f, .024f, 0),
        new Part(FUR, 0, .64f, .025f, .38f, .245f, .24f, 0),
        // Taper the ears in three steps and move the tips outward.
        new Part(FUR, -.133f, .87f, .015f, .116f, .061f, .10f, 0),
        new Part(FUR, .133f, .87f, .015f, .116f, .061f, .10f, 0),
        new Part(FUR, -.15f, .93f, .015f, .081f, .063f, .086f, 0),
        new Part(FUR, .15f, .93f, .015f, .081f, .063f, .086f, 0),
        new Part(FUR, -.167f, .992f, .015f, .046f, .051f, .065f, 0),
        new Part(FUR, .167f, .992f, .015f, .046f, .051f, .065f, 0),
        new Part(PINK, -.141f, .885f, .067f, .063f, .046f, .012f, 0),
        new Part(PINK, .141f, .885f, .067f, .063f, .046f, .012f, 0),
        new Part(PINK, -.154f, .931f, .060f, .039f, .037f, .012f, 0),
        new Part(PINK, .154f, .931f, .060f, .039f, .037f, .012f, 0),
        // Tabby stripes, green eyes with slit pupils, and two whisker pads.
        new Part(STRIPE, 0, .818f, .147f, .025f, .066f, .009f, 0),
        new Part(STRIPE, -.047f, .834f, .147f, .021f, .05f, .009f, 0),
        new Part(STRIPE, .047f, .834f, .147f, .021f, .05f, .009f, 0),
        new Part(IRIS, -.099f, .752f, .149f, .075f, .058f, .012f, 0),
        new Part(IRIS, .099f, .752f, .149f, .075f, .058f, .012f, 0),
        new Part(PUPIL, -.099f, .752f, .157f, .018f, .058f, .008f, 0),
        new Part(PUPIL, .099f, .752f, .157f, .018f, .058f, .008f, 0),
        new Part(CREAM, -.044f, .672f, .16f, .093f, .058f, .038f, 0),
        new Part(CREAM, .044f, .672f, .16f, .093f, .058f, .038f, 0),
        new Part(PINK, 0, .717f, .183f, .05f, .027f, .017f, 0),
        new Part(CREAM, -.169f, .709f, .17f, .16f, .012f, .013f, 0),
        new Part(CREAM, .169f, .709f, .17f, .16f, .012f, .013f, 0),
        new Part(CREAM, -.163f, .685f, .167f, .146f, .012f, .013f, 0),
        new Part(CREAM, .163f, .685f, .167f, .146f, .012f, .013f, 0),
        // Arms and hind legs swing in opposing pairs.
        new Part(FUR, -.157f, .409f, 0, .08f, .19f, .085f, -1),
        new Part(FUR, .157f, .409f, 0, .08f, .19f, .085f, 1),
        new Part(FUR, -.067f, 0, .027f, .097f, .33f, .14f, 2),
        new Part(FUR, .067f, 0, .027f, .097f, .33f, .14f, -2),
        // The tail runs out to one side before curling upright.
        new Part(FUR, .079f, .31f, -.125f, .16f, .066f, .08f, 0),
        new Part(STRIPE, .18f, .327f, -.158f, .082f, .064f, .071f, 0),
        new Part(FUR, .246f, .347f, -.17f, .076f, .092f, .067f, 0),
        new Part(STRIPE, .276f, .432f, -.17f, .065f, .076f, .062f, 0),
        new Part(FUR, .282f, .504f, -.17f, .056f, .08f, .055f, 0),
        new Part(STRIPE, .263f, .579f, -.161f, .061f, .061f, .052f, 0)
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
