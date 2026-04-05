package org.agmas.harpymodloader.modded_murder;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ModdedWeightRandomnessEntry {
    public final UUID uuid;
    public final Identifier role;
    public final Float weight;

    public ModdedWeightRandomnessEntry (UUID uuid, Identifier role, Float weight) {
        this.uuid = uuid;
        this.role = role;
        this.weight = weight;
    }

    @Nullable
    public Role useRole() {
        for (Role role : WatheRoles.ROLES) {
            if (role.identifier().equals(this.role)) return role;
        }
        return null;
    }
}
