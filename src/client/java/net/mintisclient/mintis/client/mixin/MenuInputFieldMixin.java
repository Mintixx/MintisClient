package net.mintisclient.mintis.client.mixin;

//? if >=1.21.2 {
import com.mojang.blaze3d.pipeline.RenderPipeline;
//?}
import net.mintisclient.mintis.client.gui.MintisFonts;
import net.mintisclient.mintis.client.gui.widget.MintisStyle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Inside Mintis menus, input fields get the Mintis look (recessed rounded box, accent ring when
 * focused) instead of vanilla's gray beveled sprite - every Mintis screen benefits without each one
 * drawing its own field background. Outside Mintis menus vanilla's sprite is drawn untouched.
 *
 * <p>Also: a borderless field (screens that draw their own box around it) puts its text at the
 * very top of the widget in vanilla; inside Mintis menus it's shifted to the vertical center.
 */
//? if <1.21.2 {
/*// 1.21.1: this feature hooks a render system that came later - left out on 1.21.1.
@Mixin(net.minecraft.client.MinecraftClient.class)
public abstract class MenuInputFieldMixin {
}
*///?} else if <26.1 {
@Mixin(net.minecraft.client.gui.widget.TextFieldWidget.class)
public abstract class MenuInputFieldMixin {

	@Redirect(method = "renderWidget", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V"))
	private void mintis$menuField(net.minecraft.client.gui.DrawContext context, RenderPipeline pipeline,
			net.minecraft.util.Identifier sprite, int x, int y, int width, int height) {
		var self = (net.minecraft.client.gui.widget.ClickableWidget) (Object) this;
		if (MintisFonts.menuScope()) {
			MintisStyle.drawInputField(context, x, y, width, height, self.isFocused(), self.isHovered());
		} else {
			context.drawGuiTexture(pipeline, sprite, x, y, width, height);
		}
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "renderWidget", at = @At("HEAD"))
	private void mintis$centerStart(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta,
			org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		var self = (net.minecraft.client.gui.widget.TextFieldWidget) (Object) this;
		mintis$centered = MintisFonts.menuScope() && !self.drawsBackground() && self.getHeight() > 9;
		if (mintis$centered) {
			context.getMatrices().pushMatrix();
			context.getMatrices().translate(0f, (self.getHeight() - 8) / 2f);
		}
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "renderWidget", at = @At("RETURN"))
	private void mintis$centerEnd(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta,
			org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		if (mintis$centered) {
			context.getMatrices().popMatrix();
			mintis$centered = false;
		}
	}

	@org.spongepowered.asm.mixin.Unique
	private boolean mintis$centered;
}
//?} else if >=26.3 {
/*@Mixin(net.minecraft.client.gui.components.EditBox.class)
public abstract class MenuInputFieldMixin {

	@Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
	private void mintis$menuField(net.minecraft.client.gui.GuiGraphicsExtractor context, RenderPipeline pipeline,
			net.minecraft.resources.Identifier sprite, int x, int y, int width, int height) {
		var self = (net.minecraft.client.gui.components.AbstractWidget) (Object) this;
		if (MintisFonts.menuScope()) {
			MintisStyle.drawInputField(context, x, y, width, height, self.isFocused(), self.isHovered());
		} else {
			context.blitSprite(pipeline, sprite, x, y, width, height);
		}
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
	private void mintis$centerStart(net.minecraft.client.gui.GuiGraphicsExtractor context, int mouseX, int mouseY, float delta,
			org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		var self = (net.minecraft.client.gui.components.EditBox) (Object) this;
		mintis$centered = MintisFonts.menuScope() && !self.isBordered() && self.getHeight() > 9;
		if (mintis$centered) {
			context.pose().pushMatrix();
			context.pose().translate(0f, (self.getHeight() - 8) / 2f);
		}
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "extractWidgetRenderState", at = @At("RETURN"))
	private void mintis$centerEnd(net.minecraft.client.gui.GuiGraphicsExtractor context, int mouseX, int mouseY, float delta,
			org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		if (mintis$centered) {
			context.pose().popMatrix();
			mintis$centered = false;
		}
	}

	@org.spongepowered.asm.mixin.Unique
	private boolean mintis$centered;
}
*///?} else {
/*@Mixin(net.minecraft.client.gui.components.EditBox.class)
public abstract class MenuInputFieldMixin {

	@Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
	private void mintis$menuField(net.minecraft.client.gui.GuiGraphicsExtractor context, RenderPipeline pipeline,
			net.minecraft.resources.Identifier sprite, int x, int y, int width, int height) {
		var self = (net.minecraft.client.gui.components.AbstractWidget) (Object) this;
		if (MintisFonts.menuScope()) {
			MintisStyle.drawInputField(context, x, y, width, height, self.isFocused(), self.isHovered());
		} else {
			context.blitSprite(pipeline, sprite, x, y, width, height);
		}
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
	private void mintis$centerStart(net.minecraft.client.gui.GuiGraphicsExtractor context, int mouseX, int mouseY, float delta,
			org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		var self = (net.minecraft.client.gui.components.EditBox) (Object) this;
		mintis$centered = MintisFonts.menuScope() && !self.isBordered() && self.getHeight() > 9;
		if (mintis$centered) {
			context.pose().pushMatrix();
			context.pose().translate(0f, (self.getHeight() - 8) / 2f);
		}
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "extractWidgetRenderState", at = @At("RETURN"))
	private void mintis$centerEnd(net.minecraft.client.gui.GuiGraphicsExtractor context, int mouseX, int mouseY, float delta,
			org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		if (mintis$centered) {
			context.pose().popMatrix();
			mintis$centered = false;
		}
	}

	@org.spongepowered.asm.mixin.Unique
	private boolean mintis$centered;
}
*///?}
