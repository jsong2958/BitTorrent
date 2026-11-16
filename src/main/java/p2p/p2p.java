package p2p;

import Peer.Peer;
import TorrentFile.TorrentFile;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter 
public class p2p {
    TorrentFile torrent;

    public byte[] download() {
        System.out.println("Starting download for " + torrent.getInfo().getName());

        for (Peer peer : torrent.getPeers()) {
            
        }

        return null;
    }
}
