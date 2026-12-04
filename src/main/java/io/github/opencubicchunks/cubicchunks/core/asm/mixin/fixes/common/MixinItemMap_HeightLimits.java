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

import static io.github.opencubicchunks.cubicchunks.api.util.Coords.blockToCube;
import static io.github.opencubicchunks.cubicchunks.api.util.Coords.blockToLocal;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.world.IColumn;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.MapData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Makes maps show the surface in cubic worlds, at whatever height it is.
 *
 * <p>Vanilla finds each map pixel's block by scanning down from the column's height map to y 0,
 * and draws bedrock wherever the height map is at or below y 1. In a cubic world the surface can
 * be anywhere: a surface below y 1 came out as bedrock, and blocks in cubes that are not loaded
 * would be generated on the spot by the scan. In a cubic world:
 * <ul>
 *     <li>a pixel whose surface cube is not loaded is left as it is, the way vanilla leaves a pixel
 *     over an empty chunk, so a map keeps what it has explored;</li>
 *     <li>the scan runs from the surface down to at most {@link #MAX_SCAN_DEPTH} blocks below it
 *     (the deepest vanilla can scan), with no bedrock cut-off;</li>
 *     <li>blocks in cubes that are not loaded read as air, so the scan never loads a cube.</li>
 * </ul>
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(ItemMap.class)
public class MixinItemMap_HeightLimits {

    @Unique private static final int MAX_SCAN_DEPTH = 256;

    /** True while updateMapData runs in a cubic world. Maps update on the server thread only. */
    @Unique private boolean cubicchunks$cubicMapUpdate;
    @Unique private int cubicchunks$pixelBlockX;
    @Unique private int cubicchunks$pixelBlockZ;
    @Unique private int cubicchunks$scanFloor;

    @Inject(method = "updateMapData", at = @At("HEAD"))
    private void cubicMapUpdateStart(World world, Entity viewer, MapData data, CallbackInfo ci) {
        cubicchunks$cubicMapUpdate = ((ICubicWorld) world).isCubicWorld();
    }

    @Inject(method = "updateMapData", at = @At("RETURN"))
    private void cubicMapUpdateEnd(World world, Entity viewer, MapData data, CallbackInfo ci) {
        cubicchunks$cubicMapUpdate = false;
    }

    @Redirect(method = "updateMapData", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;getChunk(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/world/chunk/Chunk;"))
    private Chunk rememberPixelColumn(World world, BlockPos pos) {
        cubicchunks$pixelBlockX = pos.getX();
        cubicchunks$pixelBlockZ = pos.getZ();
        return world.getChunk(pos);
    }

    @Redirect(method = "updateMapData", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;isEmpty()Z"))
    private boolean skipPixelWithoutLoadedSurface(Chunk column) {
        if (column.isEmpty()) {
            return true;
        }
        if (!cubicchunks$cubicMapUpdate) {
            return false;
        }
        int topY = column.getHeightValue(blockToLocal(cubicchunks$pixelBlockX), blockToLocal(cubicchunks$pixelBlockZ)) - 1;
        if (topY <= Coords.NO_HEIGHT) {
            return true;
        }
        return ((IColumn) column).getLoadedCube(blockToCube(topY)) == null;
    }

    @Redirect(method = "updateMapData", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;getHeightValue(II)I"))
    private int rememberScanFloor(Chunk column, int localX, int localZ) {
        int height = column.getHeightValue(localX, localZ);
        if (cubicchunks$cubicMapUpdate) {
            cubicchunks$scanFloor = (int) Math.max(Integer.MIN_VALUE, (long) height - MAX_SCAN_DEPTH);
        }
        return height;
    }

    @Redirect(method = "updateMapData", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/chunk/Chunk;getBlockState(III)Lnet/minecraft/block/state/IBlockState;"))
    private IBlockState loadedBlockStateOnly(Chunk column, int localX, int y, int localZ) {
        if (cubicchunks$cubicMapUpdate && ((IColumn) column).getLoadedCube(blockToCube(y)) == null) {
            return Blocks.AIR.getDefaultState();
        }
        return column.getBlockState(localX, y, localZ);
    }

    // "if (height <= 1) draw bedrock": the second 1 after the height map read (the first is "+ 1").
    @ModifyConstant(method = "updateMapData", constant = @Constant(intValue = 1, ordinal = 1),
            slice = @Slice(
                    from = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;getHeightValue(II)I"),
                    to = @At(value = "INVOKE", target = "Lcom/google/common/collect/Multiset;add(Ljava/lang/Object;)Z")))
    private int noBedrockCutoff(int vanillaBedrockHeight) {
        return cubicchunks$cubicMapUpdate ? Integer.MIN_VALUE : vanillaBedrockHeight;
    }

    // The scan's "y > 0" checks: down through air, the liquid test, and down through liquid.
    @ModifyConstant(method = "updateMapData",
            constant = @Constant(intValue = 0, expandZeroConditions = Constant.Condition.LESS_THAN_OR_EQUAL_TO_ZERO),
            slice = @Slice(
                    from = @At(value = "INVOKE", target = "Lnet/minecraft/world/chunk/Chunk;getHeightValue(II)I"),
                    to = @At(value = "INVOKE", target = "Lcom/google/common/collect/Multiset;add(Ljava/lang/Object;)Z")))
    private int scanFloor(int vanillaFloor) {
        return cubicchunks$cubicMapUpdate ? cubicchunks$scanFloor : vanillaFloor;
    }
}
