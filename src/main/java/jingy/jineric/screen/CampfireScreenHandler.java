package jingy.jineric.screen;

import jingy.jineric.item.JinericItems;
import jingy.jineric.screen.slot.CampfireLogSlog;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.level.Level;

public class CampfireScreenHandler extends AbstractContainerMenu {
	private final Container container;
	private final Level level;
	private final ContainerData data;

	public CampfireScreenHandler(int syncId, Inventory inventory) {
		this(syncId, inventory, ContainerLevelAccess.NULL, new SimpleContainer(5), new SimpleContainerData(8));
	}
	
	public CampfireScreenHandler(
			int syncId,
			Inventory inventory,
			ContainerLevelAccess context,
			Container container,
			ContainerData data
	) {
		super(JinericScreenHandlerType.CAMPFIRE_SCREEN_HANDLER, syncId);
		checkContainerSize(container, 5);
		checkContainerDataCount(data, 8);
		this.container = container;
		this.data = data;
		this.level = inventory.player.level();
		//  Tinder Slot
		for (int i = 0; i < 4; i++) {
			//  4 Firing Slots
			int logSlotIndex = i + 1;
			this.addSlot(
					new CampfireLogSlog(
							this, inventory.player, context, container, i,
							logSlotIndex == 1 || logSlotIndex == 4 ? 100 : 60, // X
							logSlotIndex == 1 || logSlotIndex == 2 ? 55 : 15 // Y
					)
			);
		}
		//  Tinder Slot
		this.addSlot(new Slot(container, 4, 80, 35) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(JinericItems.TINDER);
			}
		});
		//  Player Slots
		this.addStandardInventorySlots(inventory, 8, 84);
		this.addDataSlots(data);
	}

	// 0-3 cookTime	// 4-7 cookProgress
	public final float getCookingPercent(int slot) {
		return Math.clamp((float) this.data.get(slot + 4) / (float) this.data.get(slot), 0.0F, 1.0F);
	}
	
	public boolean isCampfireRecipeItem(ItemStack itemStack) {
		return this.level.recipeAccess().propertySet(RecipePropertySet.CAMPFIRE_INPUT).test(itemStack);
	}
	
	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		ItemStack emptyStack = ItemStack.EMPTY;
		ItemStack movedSlotStack = emptyStack;
		Slot movingSlot = this.slots.get(slotIndex);
		if (movingSlot.hasItem()) {
			ItemStack movingSlotStack = movingSlot.getItem();
			movedSlotStack = movingSlotStack.copy();
			// Is one of the cooking slots
			int cookingIndexStart = 0;
			int cookingIndexEnd = 4;
			int playerIndexStart = 5;
			int inventoryIndexEnd = 31;
			int playerIndexEnd = 41;
			if (slotIndex >= 0 && slotIndex < cookingIndexEnd) {
				//  Try cooking slot to player inventory
				if (!this.moveItemStackTo(movingSlotStack, 5, playerIndexEnd, true)) {
					return emptyStack;
				}
			}
			//  Is player slot
			else if (slotIndex >= playerIndexStart) {
				//  Is cookable item
				if (this.isCampfireCookable(movingSlotStack)) {
					//  Try insert into a cooking slot
					if (!this.moveItemStackTo(movingSlotStack, cookingIndexStart, playerIndexStart, false)) {
						return emptyStack;
					}
				}
				//  Is inventory slot
				else if (slotIndex < inventoryIndexEnd) {
					//  Try insert to hotbar
					if (!this.moveItemStackTo(movingSlotStack, 32, playerIndexEnd, false)) {
						return emptyStack;
					}
				}
				//  Is hotbar slot
				else {
					//  Try insert to inventory
					if (!this.moveItemStackTo(movingSlotStack, playerIndexStart, inventoryIndexEnd, false)) {
						return emptyStack;
					}
				}
			}
			
			//  If movingSlotStack has nothing in it on shift-click, do nothing
			//  Otherwise, mark the inventory as dirty (changed) due to slot changing
			if (movingSlotStack.isEmpty()) {
				movingSlot.setByPlayer(emptyStack);
			} else {
				movingSlot.setChanged();
			}
			
			if (movingSlotStack.getCount() == movedSlotStack.getCount()) {
				return emptyStack;
			}
			movingSlot.onTake(player, movingSlotStack);
		}
		return movedSlotStack;
	}
	
	@Override
	public boolean stillValid(Player player) {
		return this.container.stillValid(player);
	}
	
	private boolean isCampfireCookable(ItemStack checkedStack) {
		return this.level.recipeAccess().propertySet(RecipePropertySet.CAMPFIRE_INPUT).test(checkedStack);
	}
	
	@Override
	public MenuType<?> getType() {
		return JinericScreenHandlerType.CAMPFIRE_SCREEN_HANDLER;
	}
	
	public int getTimes(int index) {
		return this.data.get(index);
	}
}
