package com.mvd.wheel;

import com.mvd.wheel.world.VoiceCallManager;
import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EventRegistration;

@ForgeVoicechatPlugin
public class MvdVoicechatPlugin implements VoicechatPlugin {
    @Override
    public String getPluginId() {
        return MvdWheelMod.MODID;
    }

    @Override
    public void initialize(VoicechatApi api) {
        if (api instanceof VoicechatServerApi serverApi) {
            VoiceCallManager.setServerApi(serverApi);
        }
    }

    @Override
    public void registerEvents(EventRegistration registration) {
    }
}