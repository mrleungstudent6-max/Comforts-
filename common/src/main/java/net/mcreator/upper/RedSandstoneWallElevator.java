/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package net.mcreator.upper;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 紅砂岩牆會將下面容器嘅物品送上去。生存模式要先透過 Fast Trade 購買能力；冇 Fast Trade 可以用 {@link LiftPillarBlock}。
 * <p>
 * A red sandstone wall lifts items like a lift pillar, but survival players have to buy this ability with Fast Trade.
 */
public class RedSandstoneWallElevator {

    // Fast Trade 解鎖能力名稱（對應 data/upper/fasttrade_unlocks/red_sandstone_wall_elevator.json）
    public static final String UNLOCK_ID = "red_sandstone_wall_elevator";
    // 玩家標籤：fasttrade.unlock.<modid>.<unlock>，購買後由 Fast Trade 加上。不要改名，否則已購買的玩家會失效。
    public static final String UNLOCK_TAG = "fasttrade.unlock.upper." + UNLOCK_ID;
    // 區塊載入時掃描到、冇人擺過嘅牆用呢個做擁有者
    public static final UUID NO_OWNER = new UUID(0L, 0L);

    // 每個世界嘅牆同擁有者（放置者）；世界關閉後會自動清走
    private static final Map<ServerLevel, Map<BlockPos, UUID>> WALLS = Collections.synchronizedMap(new WeakHashMap<>());

    private static Map<BlockPos, UUID> walls(ServerLevel level) {
        return WALLS.computeIfAbsent(level, k -> new ConcurrentHashMap<>());
    }

    /** 創造模式自動擁有能力；生存模式需透過 Fast Trade 購買（標籤存在）。 */
    public static boolean hasAbility(Player player) {
        return player.isCreative() || player.getTags().contains(UNLOCK_TAG);
    }

    /** 擁有者必須在線且具備能力。冇擁有者嘅牆：只要有任何一個具備能力嘅玩家在線就運作。 */
    private static boolean isAbilityActive(MinecraftServer server, UUID ownerId, boolean anyAble) {
        if (NO_OWNER.equals(ownerId)) return anyAble;
        ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
        return owner != null && hasAbility(owner);
    }

    /** 由 Block.setPlacedBy 呼叫。 */
    public static void onPlaced(ServerLevel level, BlockPos pos, BlockState state, LivingEntity placer) {
        if (!state.is(Blocks.RED_SANDSTONE_WALL) || !(placer instanceof ServerPlayer player)) return;
        walls(level).put(pos.immutable(), player.getUUID());
        // 只有牆底下真係有容器先提示，唔會打擾用紅砂岩牆起屋嘅人
        if (!hasAbility(player) && ItemMover.INSTANCE.isContainer(level, pos.below())) {
            player.displayClientMessage(Component.translatable("message.upper.locked"), true);
        }
    }

    /** 由 ServerLevel.tick 呼叫。 */
    public static void onLevelTick(ServerLevel level) {
        if (level.getGameTime() % ItemMover.INTERVAL != 0) return;
        Map<BlockPos, UUID> walls = WALLS.get(level);
        if (walls == null || walls.isEmpty()) return;
        MinecraftServer server = level.getServer();
        boolean anyAble = server.getPlayerList().getPlayers().stream().anyMatch(RedSandstoneWallElevator::hasAbility);
        for (Map.Entry<BlockPos, UUID> entry : walls.entrySet()) {
            BlockPos pos = entry.getKey();
            if (!level.isLoaded(pos)) continue;
            if (!level.getBlockState(pos).is(Blocks.RED_SANDSTONE_WALL)) {
                walls.remove(pos);
            } else if (isAbilityActive(server, entry.getValue(), anyAble)) {
                ItemMover.INSTANCE.moveOne(level, pos.below(), pos.above());
            }
        }
    }

    /** 區塊載入時：先用 palette 判斷呢段有冇紅砂岩牆（冇就成段跳過），有先逐格登記。已有擁有者嘅唔覆蓋。 */
    public static void scanChunk(ServerLevel level, LevelChunk chunk) {
        LevelChunkSection[] sections = chunk.getSections();
        int bx = chunk.getPos().getMinBlockX();
        int bz = chunk.getPos().getMinBlockZ();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (section == null || section.hasOnlyAir() || !section.maybeHas(s -> s.is(Blocks.RED_SANDSTONE_WALL))) continue;
            int by = chunk.getSectionYFromSectionIndex(i) << 4;
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        if (section.getBlockState(x, y, z).is(Blocks.RED_SANDSTONE_WALL)) {
                            walls(level).putIfAbsent(new BlockPos(bx + x, by + y, bz + z), NO_OWNER);
                        }
                    }
                }
            }
        }
    }
}
