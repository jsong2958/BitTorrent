package TorrentFile;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import Peer.Peer;

public class Tracker {
    TorrentFile torrent;
    Response resp;

    public Tracker(TorrentFile torrent) {
        this.resp = null;
        this.torrent = torrent;
    }

    public List<Peer> request(byte[] peerID, int port) {
        String trackerURL = buildTrackerURL(peerID, port);
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(trackerURL))
            .version(HttpClient.Version.HTTP_1_1)
            .build();

        try {
            HttpResponse<byte[]> response = client.send(request, BodyHandlers.ofByteArray());
            Response resp = new Response();
            resp.setResponse(response.body());
            this.resp = resp;
            
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        
        return Peer.unmarshal(this.resp.getPeers());
    }

    public String buildTrackerURL(byte[] peerID, int port) {
        String encodedInfoHash = urlEncode(torrent.getInfo().getInfoHash());
        String encodedPeerID = urlEncode(peerID);

        Map<String, String> params = new LinkedHashMap<>();
        params.put("info_hash", encodedInfoHash);
        params.put("peer_id", encodedPeerID);
        params.put("port", Integer.toString(port));
        params.put("uploaded", "0");
        params.put("downloaded", "0");
        params.put("left",Integer.toString(torrent.getInfo().getLength()));
        params.put("compact", "1");

        String query = params.entrySet()
            .stream()
            .map(entry -> urlEncode(entry.getKey()) + "=" + entry.getValue())
            .collect(Collectors.joining("&"));
        
        String baseURL = torrent.getAnnounce();

        return query.isEmpty() ? baseURL : baseURL + "?" + query;
    }

    private String urlEncode(byte[] bytes) {
        StringBuilder sb = new StringBuilder();

        for (byte b : bytes) {
            int c = b & 0xFF;

            if ((c >= 'A' && c <= 'Z') ||
                (c >= 'a' && c <= 'z') ||
                (c >= '0' && c <= '9') ||
                c == '-' || c == '_' || c == '.' || c == '~') {
                sb.append((char) c);
            } else {
                sb.append(String.format("%%%02X", c));
            }
        }

        return sb.toString();
    }

    private String urlEncode(String str) {
        return URLEncoder.encode(str, StandardCharsets.UTF_8);
    }
}
