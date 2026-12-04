package com.pvp_utils_skija_patch.mixin;

import com.goxr3plus.streamplayer.stream.StreamPlayer;
import com.pvp_utils_skija_patch.audio.SoundEngineStreamPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ExecutorService;
import java.util.logging.Logger;

@Pseudo
@Mixin(targets = "com.pvp_utils.client.NeteaseMusic.MusicPlaybackService", remap = false)
public abstract class MusicPlaybackServiceMixin {
    @Group(name = "pvputilsfix$streamPlayerCtor", min = 1)
    @Redirect(method = {"<init>", "*"}, at = @At(value = "NEW",
            target = "()Lcom/goxr3plus/streamplayer/stream/StreamPlayer;"), remap = false, require = 0)
    private StreamPlayer pvputilsfix$createSoundEnginePlayer() {
        return new SoundEngineStreamPlayer();
    }

    @Group(name = "pvputilsfix$streamPlayerCtor", min = 1)
    @Redirect(method = "*", at = @At(value = "NEW",
            target = "(Ljava/util/logging/Logger;Ljava/util/concurrent/ExecutorService;Ljava/util/concurrent/ExecutorService;)Lcom/goxr3plus/streamplayer/stream/StreamPlayer;"),
            remap = false, require = 0)
    private StreamPlayer pvputilsfix$createSoundEnginePlayer(Logger logger, ExecutorService audioExecutor,
                                                           ExecutorService eventExecutor) {
        return new SoundEngineStreamPlayer(logger, audioExecutor, eventExecutor);
    }

    @Inject(method = "setPlayerGain", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void pvputilsfix$setSoundEngineGain(StreamPlayer source, float gain, CallbackInfo callback) {
        if (source instanceof SoundEngineStreamPlayer player) {
            player.setGain(gain);
            callback.cancel();
        }
    }
}
