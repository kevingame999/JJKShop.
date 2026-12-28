package com.jjkshop.economy;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CoinProvider implements ICoinHolder, ICapabilitySerializable<CompoundTag> {

    private static final String TAG_COINS = "Coins";

    private final LazyOptional<ICoinHolder> holder = LazyOptional.of(() -> this);
    private long coins;

    @Override
    public long getCoins() {
        return this.coins;
    }

    @Override
    public void setCoins(long amount) {
        this.coins = Math.max(0L, amount);
    }

    @Override
    public void addCoins(long amount) {
        setCoins(this.coins + amount);
    }

    @Override
    public boolean spend(long amount) {
        if (amount <= 0L || this.coins < amount) {
            return false;
        }
        this.coins -= amount;
        return true;
    }

    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return CAPABILITY.orEmpty(cap, this.holder);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putLong(TAG_COINS, this.coins);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        this.coins = Math.max(0L, tag.getLong(TAG_COINS));
    }

    public void invalidate() {
        this.holder.invalidate();
    }
}
