/*
 * Copyright (C) 2017-2022 Illusive Soulworks
 *
 * Comforts is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * any later version.
 *
 * Comforts is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Comforts.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.illusivesoulworks.comforts;

import com.illusivesoulworks.comforts.common.ComfortsAttachments;
import com.illusivesoulworks.comforts.common.ComfortsEvents;
import com.illusivesoulworks.comforts.common.ComfortsRegistry;
import com.illusivesoulworks.comforts.common.block.BaseComfortsBlock;
import com.illusivesoulworks.comforts.common.network.SPacketAutoSleep;
import com.illusivesoulworks.comforts.common.network.SPacketPlaceBag;
import com.illusivesoulworks.comforts.common.registry.RegistryObject;
import com.illusivesoulworks.comforts.data.HammockEnabledCondition;
import com.illusivesoulworks.comforts.data.RopesTagCondition;
import com.illusivesoulworks.comforts.data.SleepingBagEnabledCondition;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.util.EventResult;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.registry.LandPathTypeRegistry;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ComfortsFabricMod implements ModInitializer {

  @Override
  public void onInitialize() {
    ComfortsCommonMod.init();
    ComfortsAttachments.init();
    EntitySleepEvents.ALLOW_SLEEPING.register(
        (player, sleepingPos) -> ComfortsEvents.onSleep(player));
    EntitySleepEvents.ALLOW_BED.register((entity, sleepingPos, state, vanillaResult) -> {
      ComfortsConstants.Result result = ComfortsEvents.canSleep(entity.level(), sleepingPos);

      if (result == ComfortsConstants.Result.DENY) {
        return EventResult.DENY;
      } else if (result == ComfortsConstants.Result.ALLOW) {
        return EventResult.ALLOW;
      }
      return EventResult.PASS;
    });
    // Fabric API swaps the block for a vanilla bed while the sleeping position is calculated, which
    // leaves players floating above the lower sleeping bags and hammocks
    EntitySleepEvents.START_SLEEPING.register((entity, sleepingPos) -> {
      BlockState state = entity.level().getBlockState(sleepingPos);

      if (state.getBlock() instanceof BaseComfortsBlock comfortsBlock) {
        comfortsBlock.getSleepHeight(state, entity.level(), sleepingPos).ifPresent(
            height -> entity.setPos(sleepingPos.getX() + 0.5D, sleepingPos.getY() + height + 0.125D,
                sleepingPos.getZ() + 0.5D));
      }
    });
    EntitySleepEvents.STOP_SLEEPING.register((entity, sleepingPos) -> {

      if (entity instanceof Player player) {
        ComfortsEvents.onWakeUp(player);
      }
    });
    List<RegistryObject<Block>> comfortsBlocks = new ArrayList<>();
    comfortsBlocks.addAll(ComfortsRegistry.HAMMOCKS.values());
    comfortsBlocks.addAll(ComfortsRegistry.SLEEPING_BAGS.values());

    for (RegistryObject<Block> value : comfortsBlocks) {
      Block block = value.get();

      if (block instanceof BaseComfortsBlock baseComfortsBlock) {
        LandPathTypeRegistry.register(block,
                                           (state, neighbor) -> baseComfortsBlock.getBlockPathType(
                                               state, null, null, null));
      }
    }
    CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COLORED_BLOCKS).register(output -> {

      for (RegistryObject<Block> value : comfortsBlocks) {
        output.accept(value.get());
      }
    });
    CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> {

      for (RegistryObject<Block> value : comfortsBlocks) {
        output.accept(value.get());
      }
      output.accept(ComfortsRegistry.ROPE_AND_NAIL_ITEM.get());
    });
    PayloadTypeRegistry.clientboundPlay().register(SPacketPlaceBag.TYPE, SPacketPlaceBag.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketAutoSleep.TYPE, SPacketAutoSleep.STREAM_CODEC);
    ResourceConditions.register(HammockEnabledCondition.TYPE);
    ResourceConditions.register(SleepingBagEnabledCondition.TYPE);
    ResourceConditions.register(RopesTagCondition.TYPE);
  }
}
