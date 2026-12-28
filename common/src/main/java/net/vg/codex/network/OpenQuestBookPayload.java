package net.vg.codex.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
/** Server tells one player to open the quest book, e.g. after reading a quest book on a lectern. */
public record OpenQuestBookPayload(boolean lectern) implements CustomPacketPayload {
    public static final Type<OpenQuestBookPayload> TYPE = new Type<>(Identifier.parse("codex:open_quest_book"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenQuestBookPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL, OpenQuestBookPayload::lectern, OpenQuestBookPayload::new);
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
