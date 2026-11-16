package Peer;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;

@Getter 
public class Peer {
    private byte[] ip;
    private int port;

    public Peer(byte[] ip, int port) {
        this.ip = ip;
        this.port = port;
    }

    public static List<Peer> unmarshal(byte[] bytes) {
        int peerSize = 6;
        if (bytes.length % peerSize != 0) {
            throw new IllegalArgumentException(
                "Bad response from torrent: peer bytes not multiple of 6"
            );
        }

        int numPeers = bytes.length / peerSize;
        List<Peer> peerList = new ArrayList<>();
        for (int i = 0; i < numPeers; i++) {
            int offset = i * peerSize;
            byte[] ip = new byte[4];
            System.arraycopy(bytes, offset, ip, 0, 4);

            int high = bytes[offset+4] & 0xFF;
            int low = bytes[offset+5] & 0xFF;
            int port = (high << 8) | low;

            peerList.add(new Peer(ip, port));
        }

        return peerList;
    }
}
