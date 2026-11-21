package com.groid.cinematics.added.archaion.worldgen;

import com.groid.cinematics.added.archaion.registry.ACStructureProcessorTypes;
import com.mojang.serialization.Codec;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/**
 * GROID: Archaion's Ancient Keep marks where its Archaics stand with coloured concrete blocks, and its processor turned each into a 1.21 trial spawner. 1.20.1 has no
 * trial spawners, so each becomes a vanilla spawner of the same mob (few at a time, only with a player near). Archaion's vaults are not ported and are left as the
 * air they become.
 */
public class DeepslateVaultProcessor extends StructureProcessor {
    public static final Codec<DeepslateVaultProcessor> CODEC = Codec.unit(DeepslateVaultProcessor::new);
    private static final Map<Block, String> MARKERS = Map.of(
            Blocks.WHITE_CONCRETE, "groidcinematics:slated",
            Blocks.LIGHT_GRAY_CONCRETE, "groidcinematics:wight",
            Blocks.GRAY_CONCRETE, "groidcinematics:brave",
            Blocks.BLACK_CONCRETE, "groidcinematics:deepslate_sentinel",
            Blocks.YELLOW_CONCRETE, "groidcinematics:grimoray",
            Blocks.CYAN_CONCRETE, "groidcinematics:haunter");

    @Nullable
    @Override
    public StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos offset, BlockPos pos, StructureTemplate.StructureBlockInfo original,
            StructureTemplate.StructureBlockInfo processed, StructurePlaceSettings settings, @Nullable StructureTemplate template) {
        String entity = MARKERS.get(processed.state().getBlock());
        if (entity == null) {
            return processed;
        }
        CompoundTag nbt = new CompoundTag();
        nbt.putString("id", "minecraft:mob_spawner");
        CompoundTag spawnData = new CompoundTag();
        CompoundTag e = new CompoundTag();
        e.putString("id", entity);
        spawnData.put("entity", e);
        nbt.put("SpawnData", spawnData);
        ListTag potentials = new ListTag();
        CompoundTag p = new CompoundTag();
        p.put("data", spawnData.copy());
        p.putInt("weight", 1);
        potentials.add(p);
        nbt.put("SpawnPotentials", potentials);
        nbt.putShort("SpawnCount", (short) 2);
        nbt.putShort("MaxNearbyEntities", (short) 4);
        nbt.putShort("RequiredPlayerRange", (short) 14);
        nbt.putShort("SpawnRange", (short) 4);
        nbt.putShort("MinSpawnDelay", (short) 400);
        nbt.putShort("MaxSpawnDelay", (short) 900);
        nbt.putShort("Delay", (short) 40);
        return new StructureTemplate.StructureBlockInfo(processed.pos(), Blocks.SPAWNER.defaultBlockState(), nbt);
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ACStructureProcessorTypes.DEEPSLATE_VAULT.get();
    }
}
