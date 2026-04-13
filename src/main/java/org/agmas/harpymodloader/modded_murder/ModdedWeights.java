package org.agmas.harpymodloader.modded_murder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.agmas.harpymodloader.Harpymodloader;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;

public class ModdedWeights implements AutoSyncedComponent {
    public static final ComponentKey<ModdedWeights> KEY = ComponentRegistry.getOrCreate(Harpymodloader.id("moddedWeights"), ModdedWeights.class);
    public final Map<Identifier, HashMap<UUID, Float>> moddedWeights = new HashMap<>();
    public final Map<Identifier, HashMap<UUID, Float>> vannilaWeights = new HashMap<>();

    public float gap = 2;
    public float bounceBack = 1;

    public final Scoreboard scoreboard;
    public final MinecraftServer server;

    public ModdedWeights (Scoreboard scoreboard, @Nullable MinecraftServer server) {
        this.scoreboard = scoreboard;
        this.server = server;
    }

    public ModdedWeightRandomnessEntry getWeight(UUID uuid, Role role) {
        if (Harpymodloader.VANNILA_ROLES.contains(role)) {
            Float weight = vannilaWeights.getOrDefault(role.identifier(), new HashMap<>()).getOrDefault(uuid, 1f);
            return new ModdedWeightRandomnessEntry(uuid, role.identifier(), 1 / weight);
        } else {
            Float weight = moddedWeights.getOrDefault(role.identifier(), new HashMap<>()).getOrDefault(uuid, 1f);
            return new ModdedWeightRandomnessEntry(uuid, role.identifier(), 1 / weight);
        }
    }

    public void rolesPicked(List<Role> choices, List<ServerPlayerEntity> players, int totalPlayerCount, GameWorldComponent gameWorldComponent) {
        Float correct = gap * ((float)players.size() / Math.max(1, totalPlayerCount - bounceBack));
        for (ServerPlayerEntity player : players) {
            Role current = gameWorldComponent.getRole(player.getUuid());
            assert current != null;
            Identifier cid = current.identifier();
            for (Role role : choices) {
                Identifier id = role.identifier();
                Float weight = (Harpymodloader.VANNILA_ROLES.contains(role) ? vannilaWeights : moddedWeights).getOrDefault(id, new HashMap<>()).getOrDefault(player.getUuid(), 1f);
                if (id.equals(cid)) (Harpymodloader.VANNILA_ROLES.contains(role) ? vannilaWeights : moddedWeights).getOrDefault(id, new HashMap<>()).put(player.getUuid(), weight + gap);
                else (Harpymodloader.VANNILA_ROLES.contains(role) ? vannilaWeights : moddedWeights).getOrDefault(id, new HashMap<>()).put(player.getUuid(), Math.max(weight - correct, 1f));
            }
        }

    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound vannila = new NbtCompound();
        for (Identifier role : this.vannilaWeights.keySet()) {
            NbtList weights = new NbtList();

            for (Map.Entry<UUID, Float> player : this.vannilaWeights.getOrDefault(role, new HashMap<>()).entrySet()) {
                NbtCompound entry = new NbtCompound();
                entry.putUuid("uuid", player.getKey());
                entry.putFloat("weight", player.getValue());
                weights.add(entry);
            }
            String roleId = role.toString();
            vannila.put(roleId, weights);
        }
        tag.put("vannila", vannila);

        NbtCompound modded = new NbtCompound();
        for (Identifier role : this.moddedWeights.keySet()) {
            NbtList weights = new NbtList();

            for (Map.Entry<UUID, Float> player : this.moddedWeights.getOrDefault(role, new HashMap<>()).entrySet()) {
                NbtCompound entry = new NbtCompound();
                entry.putUuid("uuid", player.getKey());
                entry.putFloat("weight", player.getValue());
                weights.add(entry);
            }
            String roleId = role.toString();
            modded.put(roleId, weights);
        }
        tag.put("modded", modded);
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        NbtCompound vannila = tag.getCompound("vannila");
        for (String key : vannila.getKeys()) {
            Identifier role = Identifier.tryParse(key);
            if (role == null) continue;
            HashMap<UUID, Float> weights = this.vannilaWeights.getOrDefault(role, new HashMap<>());

            for (NbtElement elements : vannila.getList(key, NbtElement.COMPOUND_TYPE)) {
                NbtCompound entry = (NbtCompound) elements;
                if (!entry.contains("uuid") || !entry.contains("weight")) continue;
                weights.put(entry.getUuid("uuid"), entry.getFloat("weight"));
            }
            this.vannilaWeights.put(role, weights);
        }

        NbtCompound modded = tag.getCompound("modded");
        for (String key : modded.getKeys()) {
            Identifier role = Identifier.tryParse(key);
            if (role == null) continue;
            HashMap<UUID, Float> weights = this.moddedWeights.getOrDefault(role, new HashMap<>());

            for (NbtElement elements : modded.getList(key, NbtElement.COMPOUND_TYPE)) {
                NbtCompound entry = (NbtCompound) elements;
                if (!entry.contains("uuid") || !entry.contains("weight")) continue;
                weights.put(entry.getUuid("uuid"), entry.getFloat("weight"));
            }
            this.moddedWeights.put(role, weights);
        }
    }
}
