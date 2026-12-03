package dev.bipedcats;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Cat;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class CatModel {
    private static final Material FUR = Material.LIGHT_GRAY_CONCRETE;
    private static final Material STRIPE = Material.GRAY_CONCRETE;
    private static final Material CREAM = Material.WHITE_CONCRETE;
    private static final Material IRIS = Material.GREEN_CONCRETE;
    private static final Material PUPIL = Material.BLACK_CONCRETE;
    private static final Material PINK = Material.PINK_CONCRETE;

    // +Z faces forward. Animated parts rotate around the top of each limb.
    private static final Part[] PARTS = {
        // Compact body and pale cheeks, with a darker saddle across the back.
        new Part(FUR, 0, .25f, 0, .26f, .28f, .21f, 0),
        new Part(STRIPE, 0, .30f, -.085f, .24f, .21f, .07f, 0),
        new Part(CREAM, 0, .285f, .103f, .165f, .24f, .026f, 0),
        new Part(CREAM, 0, .52f, .032f, .34f, .23f, .25f, 0),
        new Part(FUR, 0, .665f, .031f, .342f, .086f, .253f, 0),
        // Short, stepped ears with pink centers.
        new Part(STRIPE, -.117f, .744f, .035f, .097f, .058f, .095f, 0),
        new Part(STRIPE, .117f, .744f, .035f, .097f, .058f, .095f, 0),
        new Part(FUR, -.13f, .801f, .034f, .061f, .039f, .072f, 0),
        new Part(FUR, .13f, .801f, .034f, .061f, .039f, .072f, 0),
        new Part(PINK, -.122f, .757f, .083f, .045f, .035f, .012f, 0),
        new Part(PINK, .122f, .757f, .083f, .045f, .035f, .012f, 0),
        // Eyes, markings and a shallow muzzle.
        new Part(STRIPE, 0, .698f, .158f, .026f, .052f, .009f, 0),
        new Part(STRIPE, -.05f, .72f, .158f, .025f, .028f, .009f, 0),
        new Part(STRIPE, .05f, .72f, .158f, .025f, .028f, .009f, 0),
        new Part(IRIS, -.096f, .628f, .159f, .061f, .043f, .012f, 0),
        new Part(IRIS, .096f, .628f, .159f, .061f, .043f, .012f, 0),
        new Part(PUPIL, -.096f, .628f, .167f, .022f, .043f, .008f, 0),
        new Part(PUPIL, .096f, .628f, .167f, .022f, .043f, .008f, 0),
        new Part(CREAM, 0, .545f, .166f, .134f, .065f, .046f, 0),
        new Part(PINK, 0, .593f, .191f, .047f, .027f, .017f, 0),
        new Part(FUR, -.125f, .599f, .158f, .067f, .012f, .01f, 0),
        new Part(FUR, .125f, .599f, .158f, .067f, .012f, .01f, 0),
        new Part(FUR, -.121f, .577f, .158f, .055f, .012f, .01f, 0),
        new Part(FUR, .121f, .577f, .158f, .055f, .012f, .01f, 0),
        // Short forelegs and pale hind legs swing in opposing pairs.
        new Part(FUR, -.156f, .343f, .021f, .077f, .138f, .088f, -1),
        new Part(FUR, .156f, .343f, .021f, .077f, .138f, .088f, 1),
        new Part(CREAM, -.069f, 0, .034f, .094f, .26f, .135f, 2),
        new Part(CREAM, .069f, 0, .034f, .094f, .26f, .135f, -2),
        // A long, narrow tail extends behind the body and curves outward.
        new Part(STRIPE, .012f, .255f, -.158f, .064f, .067f, .15f, 0),
        new Part(FUR, .045f, .273f, -.253f, .065f, .063f, .10f, 0),
        new Part(STRIPE, .091f, .302f, -.324f, .071f, .068f, .083f, 0),
        new Part(FUR, .142f, .342f, -.369f, .071f, .079f, .062f, 0),
        new Part(STRIPE, .182f, .402f, -.383f, .059f, .082f, .053f, 0)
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
