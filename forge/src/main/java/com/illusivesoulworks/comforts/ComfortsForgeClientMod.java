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

import java.lang.invoke.MethodHandles;
import com.illusivesoulworks.comforts.client.ComfortsClientEventsListener;
import com.illusivesoulworks.comforts.client.renderer.BaseComfortsBlockEntityRenderer;
import com.illusivesoulworks.comforts.client.renderer.HammockBlockEntityRenderer;
import com.illusivesoulworks.comforts.client.renderer.SleepingBagBlockEntityRenderer;
import com.illusivesoulworks.comforts.common.ComfortsRegistry;
import com.illusivesoulworks.comforts.common.registry.RegistryObject;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BedRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.DeferredRegister;

@Mod.EventBusSubscriber(modid = ComfortsConstants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ComfortsForgeClientMod {

  private static final DeferredRegister<BlockEntityRendererProvider<?, ?>> BLOCK_ENTITY_RENDERERS =
      DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, ComfortsConstants.MOD_ID);

  private static void clientSetup(final FMLClientSetupEvent evt) {
    BusGroup.DEFAULT.register(MethodHandles.lookup(), new ComfortsClientEventsListener());
  }

  public static void init(final BusGroup busGroup) {
    // Fired on the mod bus, which the annotation of this class does not cover
    FMLClientSetupEvent.getBus(busGroup).addListener(ComfortsForgeClientMod::clientSetup);
    registerRenderer(ComfortsRegistry.SLEEPING_BAG_BLOCK_ENTITY, SleepingBagBlockEntityRenderer::new);
    registerRenderer(ComfortsRegistry.HAMMOCK_BLOCK_ENTITY, HammockBlockEntityRenderer::new);
    BLOCK_ENTITY_RENDERERS.register(busGroup);
  }

  // Block entity renderers are matched to their block entity types by registry name
  private static <T extends BlockEntity> void registerRenderer(
      RegistryObject<BlockEntityType<T>> type, BlockEntityRendererProvider<T, BedRenderState> renderer) {
    BLOCK_ENTITY_RENDERERS.register(type.getId().getPath(), () -> renderer);
  }

  @SubscribeEvent
  public static void layerDefinitions(final EntityRenderersEvent.RegisterLayerDefinitions evt) {
    evt.registerLayerDefinition(BaseComfortsBlockEntityRenderer.SLEEPING_BAG_HEAD,
                                SleepingBagBlockEntityRenderer::createHeadLayer);
    evt.registerLayerDefinition(BaseComfortsBlockEntityRenderer.SLEEPING_BAG_FOOT,
                                SleepingBagBlockEntityRenderer::createFootLayer);
    evt.registerLayerDefinition(BaseComfortsBlockEntityRenderer.HAMMOCK_HEAD,
                                HammockBlockEntityRenderer::createHeadLayer);
    evt.registerLayerDefinition(BaseComfortsBlockEntityRenderer.HAMMOCK_FOOT,
                                HammockBlockEntityRenderer::createFootLayer);
  }
}
