package jingy.jineric.item.equipment;

import com.google.common.collect.Maps;
import jingy.jineric.tag.JinericItemTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import java.util.Map;

public interface JmArmorMaterials {
	//Leather: 1, 2, 3, 1, 3
	ArmorMaterial WOODEN = new ArmorMaterial(
			6,
			createDefenseMap(1, 1, 2, 1, 1),
			12, SoundEvents.ARMOR_EQUIP_GENERIC,
			0.0F, 0.0F,
			JinericItemTags.REPAIRS_WOODEN_ARMOR,
			JmEquipmentAssetKeys.WOOD
	);
	ArmorMaterial EMERALD = new ArmorMaterial(
			6,
			createDefenseMap(2, 2, 3, 3, 3),
			12, SoundEvents.ARMOR_EQUIP_GENERIC,
			0.0F, 0.0F,
			JinericItemTags.REPAIRS_EMERALD_ARMOR,
			JmEquipmentAssetKeys.EMERALD
	);

	private static Map<ArmorType, Integer> createDefenseMap(int boots, int leggings, int chestplate, int helmet, int body) {
		return Maps.newEnumMap(
				Map.of(
						ArmorType.BOOTS, boots,
						ArmorType.LEGGINGS, leggings,
						ArmorType.CHESTPLATE, chestplate,
						ArmorType.HELMET, helmet,
						ArmorType.BODY, body
				)
		);
	}
}
