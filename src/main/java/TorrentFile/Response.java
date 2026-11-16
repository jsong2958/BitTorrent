package TorrentFile;


import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import Parser.Bencoder;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class Response {
    private long interval;

    private byte[] peers;

    public Response() {
        this.interval = 0;

        this.peers = null;
    }

    @SuppressWarnings("unchecked")
    public void setResponse(byte[] resp) {
        Bencoder bn = new Bencoder(resp);
        Object root = bn.read();
        if (!(root instanceof Map)) {
            throw new IllegalArgumentException(
                "Response not of type MAP"
            );
        }

        Map<String, Object> response = (LinkedHashMap<String, Object>) root;
        if (response.containsKey("failure reason")) {
            throw new IllegalArgumentException(
                "Response failure: " + (String) response.get("failure reason")
            );
        }

        Object interval = response.get("interval");
        if (interval != null) {
            this.interval = (long) interval;
        }

        Object peers = response.get("peers");
        if (peers != null) {
            this.peers = (byte[]) peers;
        }
    
    }

    @Override 
    public boolean equals(Object obj) {
        if (obj == this) return true;

        if (obj == null | getClass() != obj.getClass()) return false;

        Response resp = (Response) obj;

        return this.interval == resp.getInterval() && Arrays.equals(this.peers, resp.getPeers());
                    
    }

}
