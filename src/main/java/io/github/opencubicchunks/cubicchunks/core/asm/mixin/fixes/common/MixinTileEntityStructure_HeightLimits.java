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
package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * A structure block in SAVE mode finds its corner blocks by searching a box around itself, and
 * vanilla's box always spans y 0 to 255. Below 0 or above 255 no corner is ever found, so
 * "Detect" fails and nothing can be saved. In a cubic world the box is instead centred on the
 * structure block, reaching as far up and down (80 blocks) as it already does sideways, and kept
 * inside the world's height range.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(TileEntityStructure.class)
public abstract class MixinTileEntityStructure_HeightLimits extends TileEntity {

    private static final int CORNER_SEARCH_RADIUS = 80;

    @ModifyArg(method = "detectSize", index = 1,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;<init>(III)V", ordinal = 0))
    private int cubicCornerSearchMinY(int vanillaMinY) {
        if (world == null || !((ICubicWorld) world).isCubicWorld()) {
            return vanillaMinY;
        }
        return Math.max(((ICubicWorld) world).getMinHeight(), pos.getY() - CORNER_SEARCH_RADIUS);
    }

    @ModifyArg(method = "detectSize", index = 1,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;<init>(III)V", ordinal = 1))
    private int cubicCornerSearchMaxY(int vanillaMaxY) {
        if (world == null || !((ICubicWorld) world).isCubicWorld()) {
            return vanillaMaxY;
        }
        return Math.min(((ICubicWorld) world).getMaxHeight() - 1, pos.getY() + CORNER_SEARCH_RADIUS);
    }
}
