package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Hovered slot and on-screen position/size of an inventory screen (Shulker Preview). */
//? if <26.1 {
@Mixin(net.minecraft.client.gui.screen.ingame.HandledScreen.class)
public interface HandledScreenAccessor {
	@Accessor("focusedSlot")
	net.minecraft.screen.slot.Slot mintis$hoveredSlot();

	@Accessor("x")
	int mintis$left();

	@Accessor("y")
	int mintis$top();

	@Accessor("backgroundWidth")
	int mintis$width();
}
//?} else {
/*@Mixin(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.class)
public interface HandledScreenAccessor {
	@Accessor("hoveredSlot")
	net.minecraft.world.inventory.Slot mintis$hoveredSlot();

	@Accessor("leftPos")
	int mintis$left();

	@Accessor("topPos")
	int mintis$top();

	@Accessor("imageWidth")
	int mintis$width();
}
*///?}
