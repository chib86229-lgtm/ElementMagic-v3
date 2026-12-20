package vn.mapha.entity;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.BiomeKeys;

/** Đăng ký quái, thuộc tính và vùng xuất hiện (spawn). */
public final class MaphaEntities {
	public static final EntityType<GoblinEntity> GOBLIN = Registry.register(Registries.ENTITY_TYPE, id("goblin"),
		FabricEntityTypeBuilder.<GoblinEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(GoblinEntity::new)
			.dimensions(EntityDimensions.fixed(0.5f, 1.3f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<MaphaSlimeEntity> SLIME = Registry.register(Registries.ENTITY_TYPE, id("slime"),
		FabricEntityTypeBuilder.<MaphaSlimeEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(MaphaSlimeEntity::new)
			.dimensions(EntityDimensions.fixed(0.52f, 0.52f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<MagicWolfEntity> WOLF = Registry.register(Registries.ENTITY_TYPE, id("wolf"),
		FabricEntityTypeBuilder.<MagicWolfEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(MagicWolfEntity::new)
			.dimensions(EntityDimensions.fixed(0.6f, 0.85f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<OrcEntity> ORC = Registry.register(Registries.ENTITY_TYPE, id("orc"),
		FabricEntityTypeBuilder.<OrcEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(OrcEntity::new)
			.dimensions(EntityDimensions.fixed(0.8f, 2.3f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<WolfKingEntity> WOLF_KING = Registry.register(Registries.ENTITY_TYPE, id("wolf_king"),
		FabricEntityTypeBuilder.<WolfKingEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(WolfKingEntity::new)
			.dimensions(EntityDimensions.fixed(1.5f, 1.9f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(96)
			.build());

	public static final EntityType<PoisonSnakeEntity> POISON_SNAKE = Registry.register(Registries.ENTITY_TYPE, id("poison_snake"),
		FabricEntityTypeBuilder.<PoisonSnakeEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(PoisonSnakeEntity::new)
			.dimensions(EntityDimensions.fixed(0.9f, 0.5f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<SuccubusEntity> SUCCUBUS = Registry.register(Registries.ENTITY_TYPE, id("succubus"),
		FabricEntityTypeBuilder.<SuccubusEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(SuccubusEntity::new)
			.dimensions(EntityDimensions.fixed(0.6f, 1.8f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, SuccubusEntity::canSpawnInFortress).fireImmune()
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<MysteriousManEntity> MYSTERIOUS_MAN = Registry.register(Registries.ENTITY_TYPE, id("mysterious_man"),
		FabricEntityTypeBuilder.<MysteriousManEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(MysteriousManEntity::new)
			.dimensions(EntityDimensions.fixed(0.6f, 1.95f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<SuccubusKingEntity> SUCCUBUS_KING = Registry.register(Registries.ENTITY_TYPE, id("succubus_king"),
		FabricEntityTypeBuilder.<SuccubusKingEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(SuccubusKingEntity::new)
			.dimensions(EntityDimensions.fixed(0.9f, 2.7f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn).fireImmune()
			.trackRangeBlocks(96)
			.build());

	public static final EntityType<FirePythonEntity> FIRE_PYTHON = Registry.register(Registries.ENTITY_TYPE, id("fire_python"),
		FabricEntityTypeBuilder.<FirePythonEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(FirePythonEntity::new)
			.dimensions(EntityDimensions.fixed(2.4f, 1.2f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn).fireImmune()
			.trackRangeBlocks(96)
			.build());

	public static final EntityType<EndEyeEntity> END_EYE = Registry.register(Registries.ENTITY_TYPE, id("end_eye"),
		FabricEntityTypeBuilder.<EndEyeEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(EndEyeEntity::new)
			.dimensions(EntityDimensions.fixed(2.4f, 2.4f))
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn)
			.trackRangeBlocks(96)
			.build());

	private MaphaEntities() {}

	private static Identifier id(String name) {
		return Identifier.of("mapha", name);
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(GOBLIN, GoblinEntity.attributes());
		FabricDefaultAttributeRegistry.register(SLIME, MaphaSlimeEntity.attributes());
		FabricDefaultAttributeRegistry.register(WOLF, MagicWolfEntity.attributes());
		FabricDefaultAttributeRegistry.register(ORC, OrcEntity.attributes());
		FabricDefaultAttributeRegistry.register(WOLF_KING, WolfKingEntity.attributes());
		FabricDefaultAttributeRegistry.register(POISON_SNAKE, PoisonSnakeEntity.attributes());
		FabricDefaultAttributeRegistry.register(SUCCUBUS, SuccubusEntity.attributes());
		FabricDefaultAttributeRegistry.register(MYSTERIOUS_MAN, MysteriousManEntity.attributes());
		FabricDefaultAttributeRegistry.register(SUCCUBUS_KING, SuccubusKingEntity.attributes());
		FabricDefaultAttributeRegistry.register(FIRE_PYTHON, FirePythonEntity.attributes());
		FabricDefaultAttributeRegistry.register(END_EYE, EndEyeEntity.attributes());

		// goblin + slime: spam khắp nơi (mọi biome Overworld)
		BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER, GOBLIN, 28, 2, 4);
		BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER, SLIME, 30, 2, 4);
		// sói lôi: đồng bằng, sa mạc, savanna
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.PLAINS, BiomeKeys.SUNFLOWER_PLAINS, BiomeKeys.DESERT,
			BiomeKeys.SAVANNA, BiomeKeys.SAVANNA_PLATEAU, BiomeKeys.WINDSWEPT_SAVANNA), SpawnGroup.MONSTER, WOLF, 14, 1, 3);
		// orc: mọi khu rừng, mỗi lần 1 con
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.FOREST, BiomeKeys.FLOWER_FOREST, BiomeKeys.BIRCH_FOREST,
			BiomeKeys.OLD_GROWTH_BIRCH_FOREST, BiomeKeys.DARK_FOREST, BiomeKeys.TAIGA, BiomeKeys.SNOWY_TAIGA,
			BiomeKeys.OLD_GROWTH_PINE_TAIGA, BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA, BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE,
			BiomeKeys.BAMBOO_JUNGLE), SpawnGroup.MONSTER, ORC, 8, 1, 1);
		// rắn độc: mọi khu rừng
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.FOREST, BiomeKeys.FLOWER_FOREST, BiomeKeys.BIRCH_FOREST,
			BiomeKeys.OLD_GROWTH_BIRCH_FOREST, BiomeKeys.DARK_FOREST, BiomeKeys.TAIGA, BiomeKeys.SNOWY_TAIGA,
			BiomeKeys.OLD_GROWTH_PINE_TAIGA, BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA, BiomeKeys.JUNGLE, BiomeKeys.SPARSE_JUNGLE,
			BiomeKeys.BAMBOO_JUNGLE), SpawnGroup.MONSTER, POISON_SNAKE, 10, 1, 2);
		// succubus: Nether (chỉ spawn trên nền gạch Nether = pháo đài Nether)
		BiomeModifications.addSpawn(BiomeSelectors.foundInTheNether(), SpawnGroup.MONSTER, SUCCUBUS, 40, 1, 2);
		// người bí ẩn: chủ yếu ở The End, hiếm ở Overworld
		BiomeModifications.addSpawn(BiomeSelectors.foundInTheEnd(), SpawnGroup.MONSTER, MYSTERIOUS_MAN, 10, 1, 1);
		BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER, MYSTERIOUS_MAN, 1, 1, 1);
		// khối END một mắt: rất hiếm ở The End
		BiomeModifications.addSpawn(BiomeSelectors.foundInTheEnd(), SpawnGroup.MONSTER, END_EYE, 1, 1, 1);
		BossSpawner.register();
	}
}
