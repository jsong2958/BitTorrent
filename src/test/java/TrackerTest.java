import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HexFormat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import TorrentFile.Response;
import TorrentFile.TorrentFile;
import TorrentFile.Tracker;


public class TrackerTest {

    private TorrentFile torrent;
    private Tracker tracker;
    private byte[] in;

    @BeforeEach
    void init() {
        try {
            URL url = TrackerTest.class.getResource("debian-13.7.0-amd64-netinst.iso.torrent");
            this.in = Files.readAllBytes(Paths.get(url.toURI()));
        }   catch (IOException | URISyntaxException e) {
            e.printStackTrace();
        }

        this.torrent = new TorrentFile(in);
        this.tracker = new Tracker(torrent);

    }

    @Test
    void setInfoHashTest() {
        
        String hash = HexFormat.of().formatHex(torrent.getInfo().getInfoHash());
        String expectedHash = "7acf8fb590b2060dd9c3146ef770169d593433b0";

        assertEquals(expectedHash, hash);
    }

    @Test 
    void buildTrackerURLTest() {
        byte[] peerID = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20};
        int port = 6882;
        String url = tracker.buildTrackerURL(peerID, port);

        String expectedURL = "http://bttracker.debian.org:6969/announce?info_hash=z%CF%8F%B5%90%B2%06%0D%D9%C3%14n%F7p%16%9DY43%B0&peer_id=%01%02%03%04%05%06%07%08%09%0A%0B%0C%0D%0E%0F%10%11%12%13%14&port=6882&uploaded=0&downloaded=0&left=792723456&compact=1";
        assertEquals(expectedURL, url);
    }

    @Test 
    void requestTest() {
        byte[] peerID = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20};
        int port = 6882;

        String trackerURL = tracker.buildTrackerURL(peerID, port);
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(trackerURL))
            .version(HttpClient.Version.HTTP_1_1)
            .build();

        try {
            HttpResponse<byte[]> response = client.send(request, BodyHandlers.ofByteArray());
            Response resp = new Response();
            resp.setResponse(response.body());
            
            Response expectedResp = new Response();
            expectedResp.setInterval(900);

            String hex = "58 A2 18 1C 5C C7 5A 71 68 A4 C8 D5 D8 C5 CF 31 C8 D5 4D 00 13 FD C8 D5 BA B6 5C 7A EA 63 3E C6 CC 37 DD CC 8C CE C7 AF C8 D5 5B D6 F3 8D AD D4 BC D1 80 41 1A E1 4D F7 B2 3A 89 3C 4E 83 33 EC D9 67 BC D1 80 3D 1A E1 3C FF AD 52 EF 5E 56 87 45 B3 1A E1 B9 62 AB 56 C0 B9 6C A2 8C 51 C0 B9 8A C7 39 26 C8 D5 3E 53 60 2A 06 FA 5D E7 BC 4E BD 63 9F 1A 69 29 E6 7D 5C 8F F6 6B 6F 88 54 36 8C 66 A6 54 A0 ED B2 F3 1A E1 91 4F B6 14 AC 9F 59 23 F8 8E D6 D8 32 2F 86 2E C8 D5 BF 65 1F 9A 1A E1 2D 50 88 CB C8 D5 6C C0 43 DB 95 31 CA 98 CF 3E 80 0C 86 52 44 84 80 C0 17 71 CA 90 FF 17 2E CD D2 1E 5D 2D 9E AD 2E AA CA 6C D9 D8 CD 3C 1A E1 89 DC 41 86 C4 ED 90 D0 C5 3D 9F C5 98 46 15 BD 1A E1";
            byte[] bytes = HexFormat.ofDelimiter(" ").parseHex(hex);
            expectedResp.setPeers(bytes);

            assertEquals(expectedResp.getInterval(), resp.getInterval());
            assertArrayEquals(expectedResp.getPeers(), resp.getPeers());
            assertEquals(expectedResp, resp);

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
            
    }

    
}
