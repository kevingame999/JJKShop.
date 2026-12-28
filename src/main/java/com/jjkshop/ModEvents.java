package com.jjkshop;

import com.jjkshop.command.JJKShopCommand;
import com.jjkshop.economy.CoinProvider;
import com.jjkshop.economy.Economy;
import com.jjkshop.economy.ICoinHolder;
import com.jjkshop.shop.ShopManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ModEvents {

    private static final String STARTED_TAG = "jjkshop_started";

    @SubscribeEvent
    public void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player player)) {
            return;
        }
        if (player.getCapability(ICoinHolder.CAPABILITY).isPresent()) {
            return;
        }
        event.addCapability(new ResourceLocation(JJKShopMod.MODID, "coins"), new CoinProvider());
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(ICoinHolder.CAPABILITY).ifPresent(oldHolder ->
                event.getEntity().getCapability(ICoinHolder.CAPABILITY).ifPresent(newHolder ->
                        newHolder.setCoins(oldHolder.getCoins())));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        if (!data.getBoolean(STARTED_TAG)) {
            data.putBoolean(STARTED_TAG, true);
            Economy.setCoins(player, Config.STARTING_COINS.get());
        }
        Economy.sync(player);
        ShopManager.get().sendSnapshotTo(player);
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        ShopManager.get().onServerStarted(event.getServer());
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        ShopManager.get().tick(event.getServer());
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        JJKShopCommand.register(event);
    }
}
