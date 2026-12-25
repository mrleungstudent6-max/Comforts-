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

package com.illusivesoulworks.comforts.common.registry;

import com.illusivesoulworks.comforts.common.registry.RegistryObject;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/**
 * A registered block that can also be used wherever its item is accepted.
 */
public record BlockRegistryObject<T extends Block>(RegistryObject<T> block)
    implements RegistryObject<T>, ItemLike {

  public static <T extends Block> BlockRegistryObject<T> wrap(RegistryObject<T> block) {
    return new BlockRegistryObject<>(block);
  }

  @Override
  public ResourceKey<T> getResourceKey() {
    return this.block.getResourceKey();
  }

  @Override
  public ResourceLocation getId() {
    return this.block.getId();
  }

  @Override
  public T get() {
    return this.block.get();
  }

  @Override
  public Holder<T> asHolder() {
    return this.block.asHolder();
  }

  @Override
  public Item asItem() {
    return this.get().asItem();
  }
}
