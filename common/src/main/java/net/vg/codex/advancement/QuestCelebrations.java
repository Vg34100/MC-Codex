package net.vg.codex.advancement;

import com.google.gson.JsonObject;
import dev.architectury.networking.NetworkManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.vg.codex.network.QuestInfoPayload;

/** Optional presentation only; never changes rewards or advancement completion. */
public final class QuestCelebrations {
    private QuestCelebrations() { }
    public static void completed(ServerPlayer p, Identifier id) {
        JsonObject q=QuestDefinitions.get(id);
        if(!q.has("celebration")||!QuestDefinitions.flag(q.getAsJsonObject("celebration"),"enabled"))return;
        JsonObject result=q.getAsJsonObject("celebration").deepCopy();result.addProperty("action","milestone");result.addProperty("success",true);Tr.put(result,"message",Tr.m("Chapter complete"));
        JsonObject packet=new JsonObject();packet.add("result",result);
        if(QuestCycles.shared(q)){
            JsonObject state=QuestRuntime.state(p,id);if(!state.has("participants"))return;
            for(var member:state.getAsJsonArray("participants")){ServerPlayer online=p.level().getServer().getPlayerList().getPlayer(java.util.UUID.fromString(member.getAsString()));if(online!=null)NetworkManager.sendToPlayer(online,new QuestInfoPayload(id,packet.toString()));}
        }else NetworkManager.sendToPlayer(p,new QuestInfoPayload(id,packet.toString()));
    }
    /** A short jingle and notice for the player who finished a quest (tab roots and plain advancements stay quiet). */
    public static void questComplete(ServerPlayer p, net.minecraft.advancements.AdvancementHolder advancement) {
        Identifier id=advancement.id();
        //? if <1.21 {
        /*if(advancement.getParent()==null)return;
        *///?} else {
        if(advancement.value().parent().isEmpty())return;
        //?}
        boolean rewards=CodexQuestIO.readClaimableRewards(AdvancementPackSync.externalPackDir()).containsKey(id);
        if(QuestDefinitions.get(id).size()==0&&!rewards)return;
        JsonObject result=new JsonObject();result.addProperty("action","quest_complete");result.addProperty("success",true);Tr.put(result,"message",Tr.m("Quest complete"));
        result.addProperty("rewards",rewards&&!QuestRuntime.allClaimed(p,id));
        JsonObject packet=new JsonObject();packet.add("result",result);
        NetworkManager.sendToPlayer(p,new QuestInfoPayload(id,packet.toString()));
    }
}
