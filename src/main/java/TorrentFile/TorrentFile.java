package TorrentFile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import Parser.*;
import Peer.Peer;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class TorrentFile {

    private String announce;
    private Info info;

    List<Peer> peers;
    Response resp;

    public TorrentFile() {};
    public TorrentFile(String announce, Info info) {
        this.announce = announce;
        this.info = info;
    }
    public TorrentFile(byte[] in) {
        setFile(in);
    }

    @SuppressWarnings("unchecked")
    public void setFile(byte[] in) {
        Bencoder bn = new Bencoder(in);
        Object root = bn.read();
        if (!(root instanceof Map)) {
            throw new IllegalArgumentException(
                "Torrent file not of type MAP"
            );
        }

        Map<String, Object> torrent = (LinkedHashMap<String, Object>) root;
        Object announce = torrent.get("announce");
        if (announce != null) {
            this.announce = new String((byte[]) announce);
        }

        Object infoMapObj = torrent.get("info");
        if (infoMapObj != null) {
            Map<String, Object> infoMap = (LinkedHashMap<String, Object>) infoMapObj;

            Info info = new Info();

            info.setInfoHash(bn.getInfoHash());

            for (Map.Entry<String, Object> entry : infoMap.entrySet()) {
                String key = entry.getKey();
                Object val = entry.getValue();

                switch (key) {
                    case "piece length":
                        info.setPieceLength(((Long) val).intValue());
                        break;
                    
                    case "name":
                        info.setName(new String((byte[]) val));
                        break;

                    case "length":
                        int len = ((Long) val).intValue();
                        info.setLength(len);
                        break;

                    case "pieces":
                        byte[] raw = (byte[]) val;
                        if (raw.length % 20 != 0) {
                            throw new IllegalArgumentException(
                                "pieces length must be a multiple of 20, but got: " + raw.length);
                        }

                        int numPieces = raw.length / 20;
                        byte[][] pieces = new byte[numPieces][20];
                        for (int i = 0; i < numPieces; i++) {
                            System.arraycopy(raw, i * 20, pieces[i], 0, 20);
                        }

                        info.setPieces(pieces);
                        break;
                }
            }
            this.info = info;
        }
    }

}