/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.neoforged.api.distmarker.Dist
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.fml.common.Mod
 *  net.neoforged.fml.loading.FMLLoader
 */
package com.beash.atmospherica;

import com.beash.atmospherica.client.ClientOnly;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLLoader;

@Mod(value="atmospherica")
public final class AtmosphericAMod {
    public static final String MODID = "atmospherica";

    public AtmosphericAMod(IEventBus modBus) {
        if (FMLLoader.getDist() == Dist.CLIENT) {
            ClientOnly.init(modBus);
        }
    }
}

