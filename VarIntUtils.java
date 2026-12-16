package net.vansen.fastserverpings.pipeline.utils;

import io.netty.buffer.ByteBuf;

public final class VarIntUtils {
    private VarIntUtils() {
    }

    public static int readVarInt(ByteBuf buf) {
        int numRead = 0;
        int result = 0;
        byte read;
        do {
            read = buf.readByte();
            int value = (read & 0b01111111);
            result |= (value << (7 * numRead));
            numRead++;
            if (numRead > 5) {
                throw new RuntimeException("VarInt is too big");
            }
        } while ((read & 0b10000000) != 0);
        return result;
    }

    public static void writeVarInt(ByteBuf buf, int value) {
        int val = value;
        do {
            byte temp = (byte) (val & 0b01111111);
            val >>>= 7;
            if (val != 0) {
                temp |= 0b10000000;
            }
            buf.writeByte(temp);
        } while (val != 0);
    }
}
