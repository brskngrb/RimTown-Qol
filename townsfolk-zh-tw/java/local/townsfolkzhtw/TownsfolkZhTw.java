package local.townsfolkzhtw;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("townsfolkzhtw")
public final class TownsfolkZhTw {
    public TownsfolkZhTw() { if (FMLEnvironment.dist == Dist.CLIENT) OnClient.listen(); }
}
