package net.iamaprogrammer.test;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.iamaprogrammer.util.WaxedItemFrameAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

public class WaxItemFramesGameTest {
    private static final BlockPos SUPPORT = new BlockPos(2, 2, 2);

    @GameTest
    public void waxedFrameRejectsRotationAndDamage(GameTestHelper helper) {
        ItemFrame frame = spawnFrame(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        use(player, frame, new ItemStack(Items.STICK), false);
        helper.assertTrue(frame.getRotation() == 1, "unwaxed frame should rotate");

        ItemStack honeycomb = new ItemStack(Items.HONEYCOMB, 2);
        use(player, frame, honeycomb, true);
        helper.assertTrue(isWaxed(frame), "sneaking with honeycomb should wax the frame");
        helper.assertTrue(honeycomb.getCount() == 1, "waxing should consume one honeycomb");
        helper.assertTrue(frame.getRotation() == 1, "waxing should not rotate the item");

        use(player, frame, new ItemStack(Items.STICK), false);
        helper.assertTrue(frame.getRotation() == 1, "waxed frame should not rotate");

        frame.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 1.0F);
        helper.assertTrue(frame.getItem().is(Items.DIAMOND) && !frame.isRemoved(), "waxed frame should keep its item");
        helper.succeed();
    }

    @GameTest
    public void axeUnwaxesAndTakesDamage(GameTestHelper helper) {
        ItemFrame frame = spawnFrame(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ((WaxedItemFrameAccess) frame).setWaxed(true);

        use(player, frame, new ItemStack(Items.IRON_AXE), false);
        helper.assertTrue(isWaxed(frame), "an axe should not unwax without sneaking");

        ItemStack axe = new ItemStack(Items.IRON_AXE);
        use(player, frame, axe, true);
        helper.assertTrue(!isWaxed(frame), "sneaking with an axe should unwax the frame");
        helper.assertTrue(axe.getDamageValue() == 1, "unwaxing should damage the axe");
        helper.assertTrue(frame.getRotation() == 0, "unwaxing should not rotate the item");

        ItemStack wornAxe = new ItemStack(Items.IRON_AXE);
        wornAxe.setDamageValue(wornAxe.getMaxDamage() - 1);
        ((WaxedItemFrameAccess) frame).setWaxed(true);
        use(player, frame, wornAxe, true);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "a worn out axe should break");

        frame.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 1.0F);
        helper.assertTrue(frame.getItem().isEmpty(), "unwaxed frame should drop its item");
        helper.succeed();
    }

    @GameTest
    public void waxedStateIsSavedAndOptional(GameTestHelper helper) {
        ItemFrame frame = spawnFrame(helper);
        ((WaxedItemFrameAccess) frame).setWaxed(true);

        runCommand(helper, "data merge entity " + frame.getStringUUID() + " {ItemRotation:3b}");
        helper.assertTrue(frame.getRotation() == 3, "the frame should have been reloaded");
        helper.assertTrue(isWaxed(frame), "waxed state should survive a save and load");

        runCommand(helper, "data remove entity " + frame.getStringUUID() + " Waxed");
        helper.assertTrue(!isWaxed(frame), "frames saved without the mod should load as unwaxed");
        helper.assertTrue(frame.getItem().is(Items.DIAMOND), "frames saved without the mod should keep their item");
        helper.succeed();
    }

    private static ItemFrame spawnFrame(GameTestHelper helper) {
        helper.setBlock(SUPPORT, Blocks.STONE);
        ItemFrame frame = new ItemFrame(helper.getLevel(), helper.absolutePos(SUPPORT.north()), Direction.NORTH);
        frame.setItem(new ItemStack(Items.DIAMOND));
        helper.getLevel().addFreshEntity(frame);
        return frame;
    }

    private static void use(Player player, ItemFrame frame, ItemStack stack, boolean sneaking) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.setShiftKeyDown(sneaking);
        frame.interact(player, InteractionHand.MAIN_HAND, frame.position());
    }

    private static void runCommand(GameTestHelper helper, String command) {
        MinecraftServer server = helper.getLevel().getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    private static boolean isWaxed(ItemFrame frame) {
        return ((WaxedItemFrameAccess) frame).isWaxed();
    }
}
