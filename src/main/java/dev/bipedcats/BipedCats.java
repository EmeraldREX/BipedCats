package dev.bipedcats;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Cat;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class BipedCats extends JavaPlugin implements Listener {
    private final Map<UUID, CatModel> models = new HashMap<>();
    private NamespacedKey bipedKey;
    private int oneIn;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        oneIn = getConfig().getInt("one-in", 100_000);
        bipedKey = new NamespacedKey(this, "biped");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getWorlds().forEach(world ->
                world.getEntitiesByClass(Cat.class).forEach(this::restore));
        getServer().getScheduler().runTaskTimer(this, this::updateModels, 1L, 2L);
    }

    @Override
    public void onDisable() {
        models.values().forEach(CatModel::remove);
        models.clear();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCatSpawn(CreatureSpawnEvent event) {
        var reason = event.getSpawnReason();
        // Paper 26.3 reports vanilla CatSpawner creations as DEFAULT.
        if (!(event.getEntity() instanceof Cat cat)
                || (reason != CreatureSpawnEvent.SpawnReason.NATURAL
                    && reason != CreatureSpawnEvent.SpawnReason.DEFAULT)
                || oneIn <= 0 || ThreadLocalRandom.current().nextInt(oneIn) != 0) {
            return;
        }
        getServer().getScheduler().runTask(this, () -> {
            if (cat.isValid()) {
                cat.getPersistentDataContainer().set(bipedKey, PersistentDataType.BYTE, (byte) 1);
                restore(cat);
            }
        });
    }

    @EventHandler
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        for (Entity entity : event.getEntities()) {
            if (entity instanceof Cat cat
                    && cat.getPersistentDataContainer().has(bipedKey, PersistentDataType.BYTE)) {
                getServer().getScheduler().runTask(this, () -> restore(cat));
            }
        }
    }

    @EventHandler
    public void onEntitiesUnload(EntitiesUnloadEvent event) {
        for (Entity entity : event.getEntities()) {
            CatModel model = models.remove(entity.getUniqueId());
            if (model != null) {
                model.remove();
            }
        }
    }

    private void restore(Cat cat) {
        if (cat.isValid() && cat.getPersistentDataContainer().has(bipedKey, PersistentDataType.BYTE)) {
            models.computeIfAbsent(cat.getUniqueId(), ignored -> new CatModel(cat));
        }
    }

    private void updateModels() {
        var iterator = models.values().iterator();
        while (iterator.hasNext()) {
            CatModel model = iterator.next();
            if (!model.cat().isValid() || model.cat().isDead()) {
                model.remove();
                iterator.remove();
                continue;
            }
            Location location = model.cat().getLocation();
            model.update(location);
        }
    }
}
