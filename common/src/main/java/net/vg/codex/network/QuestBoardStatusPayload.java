package net.vg.codex.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
/** How many quests this player can accept, claim or decide right now. Sent while they stand near a quest board. */
public record QuestBoardStatusPayload(int accept, int claim, int choices) implements CustomPacketPayload {
    public static final Type<QuestBoardStatusPayload> TYPE = new Type<>(Identifier.parse("codex:quest_board_status"));
    public static final StreamCodec<RegistryFriendlyByteBuf, QuestBoardStatusPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, QuestBoardStatusPayload::accept, ByteBufCodecs.VAR_INT, QuestBoardStatusPayload::claim,
        ByteBufCodecs.VAR_INT, QuestBoardStatusPayload::choices, QuestBoardStatusPayload::new);
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
