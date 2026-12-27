package dev.microwave;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("microwave")
public class Microwave {
    public Microwave() {
        if (FMLEnvironment.dist == Dist.CLIENT) Client.init();
    }
}
