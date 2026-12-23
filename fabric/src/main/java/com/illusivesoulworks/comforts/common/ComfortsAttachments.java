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

package com.illusivesoulworks.comforts.common;

import com.illusivesoulworks.comforts.common.capability.ISleepData;
import com.illusivesoulworks.comforts.common.capability.SleepDataImpl;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public class ComfortsAttachments {

  private static final Codec<ISleepData> SLEEP_DATA_CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
          Codec.LONG.optionalFieldOf(ISleepData.WAKE_TAG, 0L).forGetter(ISleepData::getWakeTime),
          Codec.LONG.optionalFieldOf(ISleepData.TIRED_TAG, 0L).forGetter(ISleepData::getTiredTime),
          Codec.LONG.optionalFieldOf(ISleepData.SLEEP_TAG, 0L).forGetter(ISleepData::getSleepTime)
      ).apply(instance, ComfortsAttachments::createSleepData));

  public static final AttachmentType<ISleepData> SLEEP_DATA =
      AttachmentRegistry.create(ISleepData.ID, builder -> builder
          .initializer(SleepDataImpl::new)
          .persistent(SLEEP_DATA_CODEC)
          .copyOnDeath());

  private static ISleepData createSleepData(long wakeTime, long tiredTime, long sleepTime) {
    ISleepData data = new SleepDataImpl();
    data.setWakeTime(wakeTime);
    data.setTiredTime(tiredTime);
    data.setSleepTime(sleepTime);
    return data;
  }

  public static void init() {
    // Loads this class so that the attachment type is registered before any player is loaded
  }
}
