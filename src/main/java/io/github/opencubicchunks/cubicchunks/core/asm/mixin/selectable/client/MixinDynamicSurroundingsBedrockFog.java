/*
 *  This file is part of Cubic Chunks Mod, licensed under the MIT License (MIT).
 *
 *  Copyright (c) 2015-2021 OpenCubicChunks
 *  Copyright (c) 2015-2021 contributors
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in
 *  all copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 *  THE SOFTWARE.
 */
package io.github.opencubicchunks.cubicchunks.core.asm.mixin.selectable.client;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Dynamic Surroundings thickens the fog as the player nears bedrock, working the density out from
 * the player's Y as if the bottom of the world were at y 0: from y -4 down the fog closes in to 5
 * blocks. A cubic world goes on far below that, so everything underground would sit in a wall of
 * fog. Bedrock fog is left out wherever the world reaches below y 0, and kept everywhere else.
 * {@link io.github.opencubicchunks.cubicchunks.core.asm.CubicChunksMixinConfig} only applies this
 * mixin when Dynamic Surroundings is installed.
 */
@Pseudo
@Mixin(targets = "org.orecruncher.dsurround.client.handlers.fog.BedrockFogRangeCalculator")
public class MixinDynamicSurroundingsBedrockFog {

    /**
     * Dynamic Surroundings asks OreLib whether the world shows void particles (not a flat world, and
     * a sky light) to decide whether bedrock fog applies. This answers the same question, with
     * "no" for a world whose bottom is below y 0. Not required: a Dynamic Surroundings version
     * without this call keeps its own behaviour instead of stopping the game.
     */
    @Dynamic
    @Redirect(method = "calculate", remap = false, require = 0,
            at = @At(value = "INVOKE", target = "Lorg/orecruncher/lib/WorldUtils;hasVoidPartiles(Lnet/minecraft/world/World;)Z",
                    remap = false))
    private boolean cubicchunks$hasBedrockFog(World world) {
        if (((ICubicWorld) world).isCubicWorld() && ((ICubicWorld) world).getMinHeight() < 0) {
            return false;
        }
        return world.getWorldType() != WorldType.FLAT && world.provider.hasSkyLight();
    }
}
