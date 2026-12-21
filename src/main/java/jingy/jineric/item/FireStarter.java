package jingy.jineric.item;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class FireStarter extends FlintAndSteelItem {
    public FireStarter(Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return super.useOn(context) == InteractionResult.SUCCESS ? this.breakFireStarter(context) : InteractionResult.FAIL;
    }

    public InteractionResult breakFireStarter(UseOnContext context) {
        ItemStack itemStack = context.getItemInHand();
        Level world = context.getLevel();
        itemStack.shrink(itemStack.getCount());
        BlockPos pos = context.getClickedPos();
        world.playSound(
                context.getPlayer(),
                pos.getX(), pos.getY(), pos.getZ(),
                SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.PLAYERS,
                1.0F,
                1.33F
        );
        return InteractionResult.SUCCESS;
    }
}
