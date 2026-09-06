package net.mehvahdjukaar.goated.common;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mehvahdjukaar.goated.Goated;
import net.mehvahdjukaar.moonlight.api.misc.WorldSavedData;
import net.mehvahdjukaar.moonlight.api.misc.WorldSavedDataType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RamBreakingData extends WorldSavedData {

    public static final Codec<RamBreakingData> CODEC = RecordCodecBuilder.create(i -> i.group(
            BreakMemory.CODEC.listOf().fieldOf("break_progress").forGetter(d -> List.copyOf(d.breakProgress.values()))
    ).apply(i, RamBreakingData::new));

    private static final int MAX_TIME = 20 * 10;

    private final Map<BlockPos, BreakMemory> breakProgress = new HashMap<>();

    public RamBreakingData() {
    }

    private RamBreakingData(List<BreakMemory> memories) {
        memories.forEach(m -> this.breakProgress.put(m.getPos(), m));
    }

    public static RamBreakingData get(ServerLevel level) {
        return Goated.RAM_BREAKING_DATA.getData(level);
    }

    @Override
    public WorldSavedDataType<RamBreakingData> getType() {
        return Goated.RAM_BREAKING_DATA;
    }

    public void validateAll(ServerLevel level) {
        if (breakProgress.isEmpty()) return;

        for (BlockPos pos : new ArrayList<>(breakProgress.keySet())) {
            var m = breakProgress.get(pos);
            if (m == null) {
                continue;
            }
            if (m.getTimestamp() == 0) {
                m.setTimestamp(level.getGameTime());
                continue;
            }
            if (level.getBlockState(pos) != m.getState() || level.getGameTime() - m.getTimestamp() > MAX_TIME) {
                level.destroyBlockProgress(m.getBreakerId(), pos, -1);
                breakProgress.remove(pos);
                this.setDirty();
            }
        }
    }

    public BreakMemory getOrCreateBreakMemory(BlockPos pos, BlockState state) {
        var memory = breakProgress.get(pos);
        if (memory == null || memory.getState() != state) {
            memory = new BreakMemory(state, pos);
            breakProgress.put(pos, memory);
        }
        this.setDirty();
        return memory;
    }
}
