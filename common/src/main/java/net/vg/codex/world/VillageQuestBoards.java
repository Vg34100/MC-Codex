package net.vg.codex.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.vg.codex.mixin.StructureTemplatePoolAccessor;

/** Adds a small Quest Board piece next to village streets, in every vanilla village type. */
public final class VillageQuestBoards {
    private VillageQuestBoards() {}
    private static final String[] TYPES = {"plains", "desert", "savanna", "snowy", "taiga"};
    /** Low weight: about one board per village, sometimes none or two. */
    private static final int WEIGHT = 1;

    public static void add(MinecraftServer server) {
        //? if <26.1 {
        /*var pools = server.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        *///?} else {
        var pools = server.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
        //?}
        for (String type : TYPES) {
            var key = ResourceKey.create(Registries.TEMPLATE_POOL, Identifier.parse("minecraft:village/" + type + "/houses"));
            //? if <26.1 {
            /*StructureTemplatePool pool = pools.get(key);
            *///?} else {
            StructureTemplatePool pool = pools.get(key).map(holder -> holder.value()).orElse(null);
            //?}
            if (pool == null) continue;
            StructurePoolElement piece = StructurePoolElement.single("codex:village/" + type + "_quest_board").apply(StructureTemplatePool.Projection.RIGID);
            var templates = ((StructureTemplatePoolAccessor) pool).codex$templates();
            for (int i = 0; i < WEIGHT; i++) templates.add(piece);
        }
    }
}
