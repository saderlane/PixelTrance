package net.saderlane.pixeltrance.networking.packet;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.saderlane.pixeltrance.PixelTrance;

public record SuggestionS2C(String text, int durationTicks) implements CustomPacketPayload {

    // registers ID of the packet to "sync_suggestion"
    public static final Type<SuggestionS2C> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(PixelTrance.MOD_ID, "sync_suggestion"));


    // Encodes and decodes the data in packet
    public static final StreamCodec<ByteBuf, SuggestionS2C> STREAM_CODEC = StreamCodec.composite(
            // Send trance data
            ByteBufCodecs.STRING_UTF8,
            SuggestionS2C::text,

            // Send focus data
            ByteBufCodecs.VAR_INT,
            SuggestionS2C::durationTicks,

            SuggestionS2C::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

}

