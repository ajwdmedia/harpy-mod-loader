package org.agmas.harpymodloader.modded_murder;

import dev.doctor4t.wathe.api.Role;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import org.agmas.harpymodloader.Harpymodloader;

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

    public ModdedWeightRandomnessEntry draw(ServerWorld world) {
        float total = 0;
        for (ModdedWeightRandomnessEntry entry : pool) {
            total += entry.weight;
        }
        float random = world.getRandom().nextFloat() * total;

        float pick = 0;
        for (ModdedWeightRandomnessEntry entry : pool) {
            pick += entry.weight;
            if (pick < random) {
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

    public void wipePoolPlayer(UUID uuid) {
        pool.removeIf(entry -> entry.uuid.equals(uuid));
    }

    public void wipePool() {
        pool.clear();
    }

}
