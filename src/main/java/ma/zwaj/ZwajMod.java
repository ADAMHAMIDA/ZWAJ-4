package ma.zwaj;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ZwajMod implements ModInitializer {
    private static final String TAG = "zwaj_";
    private int ticks = 0;

    @Override
    public void onInitialize() {
        // Right-click 3la villager kbir b diamond = zwaj
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClientSide() || player.isSpectator() || hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }
            if (!(entity instanceof Villager villager) || villager.isBaby()) {
                return InteractionResult.PASS;
            }
            ItemStack stack = player.getMainHandItem();
            if (!stack.is(Items.DIAMOND) || !(player instanceof ServerPlayer sp)) {
                return InteractionResult.PASS;
            }
            if (villager.getTags().stream().anyMatch(t -> t.startsWith(TAG))) {
                sp.sendSystemMessage(Component.literal("Had l villager deja mzowej."));
                return InteractionResult.SUCCESS;
            }
            villager.addTag(TAG + sp.getUUID());
            villager.setPersistenceRequired();
            if (!sp.isCreative()) {
                stack.shrink(1);
            }
            ((ServerLevel) world).sendParticles(ParticleTypes.HEART,
                    villager.getX(), villager.getY() + 2.0, villager.getZ(),
                    10, 0.4, 0.3, 0.4, 0.0);
            sp.sendSystemMessage(Component.literal("Mabrouk! Tzowejti."));
            return InteractionResult.SUCCESS;
        });

        // Z-zawj/z-zawja kaytb3ek ila kenti qrib
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (++ticks % 10 != 0) {
                return;
            }
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.isSpectator()) {
                    continue;
                }
                String mine = TAG + player.getUUID();
                for (Villager v : player.level().getEntitiesOfClass(Villager.class,
                        player.getBoundingBox().inflate(32), e -> e.getTags().contains(mine))) {
                    if (!v.isSleeping() && v.distanceToSqr(player) > 9) {
                        v.getBrain().setMemory(MemoryModuleType.WALK_TARGET,
                                new WalkTarget(player, 0.6F, 2));
                    }
                }
            }
        });
    }
}
