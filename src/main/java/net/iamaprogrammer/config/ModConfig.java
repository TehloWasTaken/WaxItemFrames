package net.iamaprogrammer.config;

import com.google.gson.annotations.SerializedName;
import net.iamaprogrammer.WaxItemFrames;
import net.iamaprogrammer.config.core.Config;

public class ModConfig implements Config {
    @SerializedName("fix_item_frame_when_waxed")
    private boolean fixItemFrameWhenWaxed = false;

    public boolean isItemFrameFixedWhenWaxed() {
        return this.fixItemFrameWhenWaxed;
    }

    @Override
    public String fileName() {
        return WaxItemFrames.MOD_ID;
    }
}
