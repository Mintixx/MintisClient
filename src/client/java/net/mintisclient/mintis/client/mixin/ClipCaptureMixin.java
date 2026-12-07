package net.mintisclient.mintis.client.mixin;

//? if <26.1 {
import net.minecraft.client.render.GameRenderer;
//?} else {
/*import net.minecraft.client.renderer.GameRenderer;
*///?}
import net.mintisclient.mintis.client.clips.ClipRecorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** End of a rendered frame (world + HUD + screens are in the main target): hands it to the clip recorder. */
@Mixin(GameRenderer.class)
public abstract class ClipCaptureMixin {

	@Inject(method = "render", at = @At("RETURN"))
	private void mintis$captureClipFrame(CallbackInfo ci) {
		ClipRecorder.onFrameRendered();
		net.mintisclient.mintis.client.devtools.FrameDump.onFrame();
	}
}
