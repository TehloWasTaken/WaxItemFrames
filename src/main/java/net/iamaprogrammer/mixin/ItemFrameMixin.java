package net.iamaprogrammer.mixin;

import net.iamaprogrammer.WaxItemFrames;
import net.iamaprogrammer.util.WaxedItemFrameAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemFrame.class)
public abstract class ItemFrameMixin extends HangingEntity implements WaxedItemFrameAccess {
    @Unique
    private static final SoundEvent WAX_ON_SOUND = SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("item.honeycomb.wax_on"));

    @Unique
    private static final int WAX_ON_LEVEL_EVENT = 3003;

    @Unique
    private boolean waxed;

    protected ItemFrameMixin(EntityType<? extends HangingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void waxitemframes$wax(Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        if (this.level().isClientSide() || !player.isShiftKeyDown()) {
            return;
        }

        ItemStack stack = player.getItemInHand(hand);
        if (!this.isWaxed() && stack.getItem() instanceof HoneycombItem) {
            this.setWaxed(true);
            stack.consume(1, player);
            this.playSound(WAX_ON_SOUND, 1.0F, 1.0F);
            this.level().levelEvent(WAX_ON_LEVEL_EVENT, this.blockPosition(), 0);
            cir.setReturnValue(InteractionResult.SUCCESS);
        } else if (this.isWaxed() && stack.is(ItemTags.AXES)) {
            this.setWaxed(false);
            stack.hurtAndBreak(1, player, hand);
            this.playSound(SoundEvents.WAXED_SIGN_INTERACT_FAIL, 1.0F, 1.0F);
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @Inject(
        method = "interact",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/decoration/ItemFrame;getRotateItemSound()Lnet/minecraft/sounds/SoundEvent;"),
        cancellable = true
    )
    private void waxitemframes$lockRotation(Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        if (this.isWaxed()) {
            this.playSound(SoundEvents.WAXED_SIGN_INTERACT_FAIL, 1.0F, 1.0F);
            cir.setReturnValue(InteractionResult.PASS);
        }
    }

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void waxitemframes$lockItem(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        if (this.isWaxed()) {
            this.playSound(SoundEvents.WAXED_SIGN_INTERACT_FAIL, 1.0F, 1.0F);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "survives", at = @At("HEAD"), cancellable = true)
    private void waxitemframes$surviveWithoutSupport(CallbackInfoReturnable<Boolean> cir) {
        if (WaxItemFrames.config.isItemFrameFixedWhenWaxed() && this.isWaxed()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void waxitemframes$saveWaxed(ValueOutput output, CallbackInfo ci) {
        output.putBoolean("Waxed", this.isWaxed());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void waxitemframes$loadWaxed(ValueInput input, CallbackInfo ci) {
        this.setWaxed(input.getBooleanOr("Waxed", false));
    }

    @Override
    public void setWaxed(boolean waxed) {
        this.waxed = waxed;
    }

    @Override
    public boolean isWaxed() {
        return this.waxed;
    }
}
