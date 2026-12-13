package fr.baptistecrts.rupture.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Objet simple avec une ligne d'aide (clé tooltip.rupture.<nom>). */
public class TooltipItem extends Item {
    private final String key;

    public TooltipItem(Properties props, String name) {
        super(props);
        this.key = "tooltip.rupture." + name;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }
}
