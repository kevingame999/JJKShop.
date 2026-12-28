package com.jjkshop.economy;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public interface ICoinHolder {

    Capability<ICoinHolder> CAPABILITY = CapabilityManager.get(new CapabilityToken<ICoinHolder>() {
    });

    long getCoins();

    void setCoins(long amount);

    void addCoins(long amount);

    boolean spend(long amount);
}
