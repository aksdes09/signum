package com.aksdes.signum.atlas;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import org.joml.Vector4f;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Одна страница атласа: цвет RGBA8 + глубина (текст табличек рисуется с polygon offset,
 * обводка светящегося текста — поверх, поэтому глубина при запекании нужна).
 */
public final class AtlasPage implements AutoCloseable {

	public final int index;
	public final int size;
	public final Identifier textureId;
	public final RenderType renderType;
	public final ShelfPacker packer;
	private final TextureTarget target;
	/** Момент, когда страница стала пустой (для выгрузки лишних страниц). */
	public long emptySince;

	public AtlasPage(final int index, final int size, final long now) {
		this.index = index;
		this.size = size;
		this.target = new TextureTarget("Signum sign atlas #" + index, size, size, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
		this.textureId = Identifier.fromNamespaceAndPath("signum", "atlas/" + index);
		// 26.4: render target отдаётся TextureManager'у как внешняя текстура; NEAREST — как у ванильного шрифта.
		final TextureResources texture = new TextureResources(this.target.getColorTexture(), this.target.getColorTextureView(),
				RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
		Minecraft.getInstance().getTextureManager().registerProvider(this.textureId, new ExternalTextureProvider(texture));
		this.renderType = RenderTypes.text(this.textureId);
		this.packer = new ShelfPacker(size, size);
		this.emptySince = now;
		// Содержимое свежей текстуры не определено (особенно на Vulkan) — чистим целиком.
		RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(
				this.target.getColorTexture(), new Vector4f(0F), this.target.getDepthTexture(), 0D);
	}

	public TextureTarget target() {
		return this.target;
	}

	/**
	 * Очищает прямоугольник перед запеканием новой ячейки (координаты региона — сверху вниз).
	 * В 26.4 частичной очистки текстуры больше нет: очищает пустой render pass с областью отрисовки.
	 */
	public void clearRegion(final ShelfPacker.Region r) {
		// Проход открывается только ради очистки: закрываем сразу, рисовать в нём нечего.
		RenderSystem.getDevice().createCommandEncoder().createRenderPass(
				() -> "Signum clear atlas cell", RenderPassLayouts.COLOR_DEPTH,
				this.target.getColorTextureView(), Optional.of(new Vector4f(0F)),
				this.target.getDepthTextureView(), OptionalDouble.of(0D),
				new RenderPass.RenderArea(r.x, this.size - r.y - r.height, r.width, r.height)).close();
	}

	@Override
	public void close() {
		Minecraft.getInstance().getTextureManager().release(this.textureId);
		this.target.destroyBuffers();
	}
}
