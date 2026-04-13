package org.agmas.harpymodloader.modded_murder;

import dev.doctor4t.wathe.api.Role;
import net.fabricmc.loader.impl.util.log.Log;
import net.fabricmc.loader.impl.util.log.LogCategory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import org.agmas.harpymodloader.Harpymodloader;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

public class ModdedWeightPool {

    public HashSet<ModdedWeightRandomnessEntry> pool = new HashSet<>();

    public void setupPool(List<UUID> uuids, List<Role> roles, ModdedWeights weights) {
        for (UUID player : uuids) {
            for (Role role : roles) {
                pool.add(weights.getWeight(player, role));
            }
        }
    }

    @Nullable
    public ModdedWeightRandomnessEntry draw(ServerWorld world) {
        float total = 0;
        for (ModdedWeightRandomnessEntry entry : pool) {
            total += entry.weight;
        }
        float random = world.getRandom().nextFloat() * total;

        float pick = 0;
        for (ModdedWeightRandomnessEntry entry : pool) {
            pick += entry.weight;
            if (random < pick) {
                return entry;
            }
        }

        Log.warn(LogCategory.LOG, "Returning null from draw (please try to avoid this)");
        Log.warn(LogCategory.LOG, "There are " + pool.size() + " entries to choose from");
        Log.warn(LogCategory.LOG, "Picked " + random + "; Total was " + total + "; Pick ended up at " + pick);
        return null;
    }

    @Nullable
    public ModdedWeightRandomnessEntry drawWithRole(Role role, ServerWorld world) {
        List<ModdedWeightRandomnessEntry> filtered = pool.stream().filter(it -> it.role.equals(role.identifier())).toList();

        float total = 0;
        for (ModdedWeightRandomnessEntry entry : filtered) {
            total += entry.weight;
        }
        float random = world.getRandom().nextFloat() * total;

        float pick = 0;
        for (ModdedWeightRandomnessEntry entry : filtered) {
            pick += entry.weight;
            if (random < pick) {
                return entry;
            }
        }

        return null;
    }

    public boolean empty() {
        return pool.isEmpty();
    }

    public void wipePoolRole(Role role) {
        Identifier id = role.identifier();
        pool.removeIf(entry -> entry.role.equals(id));
    }

    public void removeRolesIfMaximumReached(int hardLimit, List<Role> roles) {
        for (Role role : roles) {
            int maxForThisRole = Math.min(hardLimit, Harpymodloader.ROLE_MAX.getOrDefault(role.identifier(), 9999));
            if (roles.stream().filter(it -> it.identifier().equals(role.identifier())).count() >= maxForThisRole) {
                this.wipePoolRole(role);
            }
        }
    }

    public void removeRolesIfMinimumImpossible(int remaining, List<Role> roles) {
        for (Role role : roles) {
            int minForThisRole = Harpymodloader.ROLE_MAX.getOrDefault(role.identifier(), 1);
            if (remaining < minForThisRole) {
                this.wipePoolRole(role);
            }
        }
    }

    public void wipePoolPlayer(UUID uuid) {
        pool.removeIf(entry -> entry.uuid.equals(uuid));
    }

    public void wipePool() {
        pool.clear();
    }

}
