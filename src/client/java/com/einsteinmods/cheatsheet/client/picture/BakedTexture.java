package com.einsteinmods.cheatsheet.client.picture;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

/**
 * An atlas's baked image, registered with the texture manager so blits can draw it with the
 * premultiplied-alpha GUI pipeline. Baked at the sheet scale, so it is sampled pixel for pixel.
 * Registered the way vanilla registers its own GPU textures ({@code MapTextureManager}): the
 * texture manager only holds the handle, so {@link #release} closes the GPU texture itself.
 */
final class BakedTexture {
  private final TextureResources resources;
  private final int scale;

  BakedTexture(GpuTexture texture, GpuTextureView textureView, int scale) {
    this.resources =
        new TextureResources(
            texture,
            textureView,
            RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
    this.scale = scale;
  }

  /** Makes the texture drawable under {@code textureId}. */
  void register(Identifier textureId) {
    Minecraft.getInstance()
        .getTextureManager()
        .registerProvider(textureId, new ExternalTextureProvider(resources));
  }

  /** Forgets {@code textureId} and frees the GPU texture. */
  void release(Identifier textureId) {
    Minecraft.getInstance().getTextureManager().release(textureId);
    resources.close();
  }

  /** Texture pixels per sheet pixel. */
  int scale() {
    return scale;
  }

  int width() {
    return resources.texture().getWidth(0);
  }

  int height() {
    return resources.texture().getHeight(0);
  }
}
