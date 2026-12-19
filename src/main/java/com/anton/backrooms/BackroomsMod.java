package com.anton.backrooms;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Random;

@Mod(BackroomsMod.MODID)
public class BackroomsMod {
    public static final String MODID = "backrooms";

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Block> YELLOW_PATCH = BLOCKS.register("yellow_patch", () ->
            new CarpetBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(0.1F)
                    .noCollission()
                    .instabreak()));

    public static final RegistryObject<Item> YELLOW_PATCH_ITEM = ITEMS.register("yellow_patch", () ->
            new BlockItem(YELLOW_PATCH.get(), new Item.Properties()));

    public BackroomsMod() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(this::addCreative);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(YELLOW_PATCH_ITEM);
        }
    }

    @SubscribeEvent
    public void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.getPersistentData().getBoolean("backrooms_patch_spawned")) return;

        ServerLevel level = player.serverLevel();
        BlockPos patchPos = level.getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                player.blockPosition()).offset(3, 0, 2);

        level.setBlock(patchPos, YELLOW_PATCH.get().defaultBlockState(), 3);
        player.getPersistentData().putBoolean("backrooms_patch_spawned", true);
        player.sendSystemMessage(Component.literal("§eЧто это за жёлтое пятно?.. Наступи на него."));
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.getPersistentData().getBoolean("backrooms_entered")) return;

        // Carpet has no collision, so the player's feet can occupy the same block position.
        BlockPos patchPos = player.blockPosition();
        if (!player.serverLevel().getBlockState(patchPos).is(YELLOW_PATCH.get())) {
            patchPos = patchPos.below();
        }
        if (!player.serverLevel().getBlockState(patchPos).is(YELLOW_PATCH.get())) return;

        player.serverLevel().setBlock(patchPos, Blocks.AIR.defaultBlockState(), 3);
        player.getPersistentData().putBoolean("backrooms_entered", true);
        player.sendSystemMessage(Component.literal("§6Ты проваливаешься сквозь пол... Добро пожаловать в Бэкрумс."));
        enterBackrooms(player);
    }

    private void enterBackrooms(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        int ox = 1200 + Math.floorMod(player.getUUID().hashCode(), 5000);
        int oz = 1200 + Math.floorMod(player.getUUID().toString().hashCode(), 5000);
        BlockPos origin = new BlockPos(ox, 80, oz);

        buildMaze(level, origin);
        player.teleportTo(level, ox + 2.5, 82, oz + 2.5, player.getYRot(), 0);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;

        Random random = new Random(player.getUUID().getLeastSignificantBits());
        for (int i = 0; i < 7; i++) {
            Zombie monster = EntityType.ZOMBIE.create(level);
            if (monster == null) continue;

            // Pick an open cell so entities do not start inside maze walls.
            int x = ox + 2;
            int z = oz + 2;
            for (int attempt = 0; attempt < 100; attempt++) {
                int candidateX = ox + 1 + random.nextInt(30);
                int candidateZ = oz + 1 + random.nextInt(30);
                BlockPos feet = new BlockPos(candidateX, 81, candidateZ);
                if (level.getBlockState(feet).isAir()
                        && level.getBlockState(feet.above()).isAir()) {
                    x = candidateX;
                    z = candidateZ;
                    break;
                }
            }

            monster.moveTo(x + 0.5, 81, z + 0.5, random.nextFloat() * 360F, 0);
            monster.setCustomName(Component.literal("§8Сущность"));
            monster.setCustomNameVisible(false);
            monster.setHealth(20.0F);
            monster.setCanPickUpLoot(false);
            level.addFreshEntity(monster);
        }
    }

    private void buildMaze(ServerLevel level, BlockPos origin) {
        int width = 32;
        int depth = 32;

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                level.setBlock(origin.offset(x, 0, z), Blocks.YELLOW_CARPET.defaultBlockState(), 3);
                level.setBlock(origin.offset(x, 5, z), Blocks.SMOOTH_SANDSTONE.defaultBlockState(), 3);

                boolean outerWall = x == 0 || z == 0 || x == width - 1 || z == depth - 1;
                boolean dividerWall = (x == 8 || x == 16 || x == 24)
                        && z % 7 != 3 && z % 7 != 4;
                boolean crossWall = (z == 10 || z == 21)
                        && x % 8 != 3 && x % 8 != 4;

                for (int y = 1; y < 5; y++) {
                    if (outerWall || dividerWall || crossWall) {
                        level.setBlock(origin.offset(x, y, z), Blocks.YELLOW_CONCRETE.defaultBlockState(), 3);
                    } else {
                        level.setBlock(origin.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                    }
                }

                if ((x + z) % 9 == 0) {
                    level.setBlock(origin.offset(x, 4, z), Blocks.SEA_LANTERN.defaultBlockState(), 3);
                }
            }
        }

        // Clear a safe entrance and a short starting corridor.
        for (int x = 1; x < 6; x++) {
            for (int z = 1; z < 6; z++) {
                for (int y = 1; y < 5; y++) {
                    level.setBlock(origin.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }
}