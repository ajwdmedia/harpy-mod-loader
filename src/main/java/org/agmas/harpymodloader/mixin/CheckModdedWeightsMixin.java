package org.agmas.harpymodloader.mixin;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.cca.ScoreboardRoleSelectorComponent;
import dev.doctor4t.wathe.client.gui.RoleAnnouncementTexts;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.agmas.harpymodloader.Harpymodloader;
import org.agmas.harpymodloader.config.HarpyModLoaderConfig;
import org.agmas.harpymodloader.modded_murder.ModdedWeightRandomnessEntry;
import org.agmas.harpymodloader.modded_murder.ModdedWeights;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.UUID;

@Mixin(ScoreboardRoleSelectorComponent.class)
public class CheckModdedWeightsMixin {
    @Inject(method = "checkWeights", at = @At("HEAD"), cancellable = true)
    public void a(ServerCommandSource source, CallbackInfo ci) {
        ModdedWeights weights = ModdedWeights.KEY.get(source.getWorld().getScoreboard());

        Harpymodloader.refreshRoles();
        HashMap<Role, Float> roleTotals = new HashMap<>();

        for (Role role : WatheRoles.ROLES) {
            if (Harpymodloader.SPECIAL_ROLES.contains(role)) continue;
            if (HarpyModLoaderConfig.HANDLER.instance().disabled.contains(role.identifier().toString())) continue;
            if (!roleTotals.containsKey(role)) roleTotals.put(role, 0f);

            for (ServerPlayerEntity player : source.getWorld().getPlayers()) {
                ModdedWeightRandomnessEntry entry = weights.getWeight(player.getUuid(), role);
                roleTotals.put(role, roleTotals.get(role) + entry.weight);
            }
        }

        MutableText text = Text.literal("Role Weights:").formatted(Formatting.GRAY);

        for(ServerPlayerEntity player : source.getWorld().getPlayers()) {
            text = text.append("\n").append(player.getDisplayName());
            for (Role role : WatheRoles.ROLES) {
                if (Harpymodloader.SPECIAL_ROLES.contains(role)) continue;
                if (HarpyModLoaderConfig.HANDLER.instance().disabled.contains(role.identifier().toString())) {
                    text.append(Text.literal("\n  ").append(role.identifier()+"").withColor(role.color()).append(Text.literal(" [disabled] ").withColor(0xff0000)));
                    continue;
                }
                ModdedWeightRandomnessEntry entry = weights.getWeight(player.getUuid(), role);
                double roleWeight = entry.weight;
                double rolePercentage = roleWeight / roleTotals.getOrDefault(role,1f) * 100.0F;
                text.append(Text.literal("\n  ").append(role.identifier()+"").append(Text.literal(" (")).withColor(role.color()).append(Text.literal("%.2f".formatted(roleWeight)).withColor(8421504)).append(Text.literal("): ").withColor(role.color())).append(Text.literal("%.2f%%".formatted(rolePercentage)).withColor(8421504)));
            }
        }

        source.sendMessage(text);
        ci.cancel();
    }
}
