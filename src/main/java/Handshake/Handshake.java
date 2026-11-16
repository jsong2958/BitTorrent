package Handshake;

import java.nio.charset.StandardCharsets;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter 
public class Handshake {
    public static final byte pstrlen = 0x13;
    private static final String pstr = "BitTorrent protocol";

    private byte[] infoHash;
    private byte[] peerID;

    public Handshake(byte[] infoHash, byte[] peerID) {
        this.infoHash = infoHash;
        this.peerID = peerID;
    }

    public byte[] build() {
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
}
