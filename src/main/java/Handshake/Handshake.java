package Handshake;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter 
public class Handshake {
    private static final byte pstrlen = 0x13;
    private static final String pstr = "BitTorrent protocol";

    public static final int HANDSHAKE_LENGTH = 68;
    private static final int INFO_HASH_LENGTH = 20;
    private static final int INFO_HASH_OFFSET = 28;

    public static byte[] build(byte[] infoHash, byte[] peerID) {
        byte[] buffer = new byte[49+pstrlen];

        buffer[0] = pstrlen;
        
        int cur = 1;
        byte[] pstrBytes = pstr.getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(pstrBytes, 0, buffer, cur, pstrlen);
        cur += pstrlen;

        byte[] reservedBytes = {0, 0, 0, 0, 0, 0, 0, 0};
        System.arraycopy(reservedBytes, 0, buffer, cur, reservedBytes.length);
        cur += reservedBytes.length;

        System.arraycopy(infoHash, 0, buffer, cur, infoHash.length);
        cur += infoHash.length;

        System.arraycopy(peerID, 0, buffer, cur, peerID.length);

        return buffer;
    }

    public static boolean validateInfoHash(byte[] request, byte[] response) {
        return Arrays.equals(
            request, INFO_HASH_OFFSET, INFO_HASH_LENGTH + INFO_HASH_OFFSET,
            response, INFO_HASH_OFFSET, INFO_HASH_LENGTH + INFO_HASH_OFFSET
        );
    }
}
