package jingy.jineric.item;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class BreathingRodItem extends Item {
    public BreathingRodItem(Item.Properties properties) {
        super(properties);
    }

    public static ItemAttributeModifiers buildAttributes(float oxygen_bonus_amount) {
        return ItemAttributeModifiers.builder()
                .add(
                        Attributes.OXYGEN_BONUS,
                        new AttributeModifier(Identifier.withDefaultNamespace("oxygen_bonus"), oxygen_bonus_amount, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.HAND)
                .build();
    }
}
