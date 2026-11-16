package Parser;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Bencoder {


    private final byte[] in;
    private int i;
    private byte[] infoHash;
    private int depth;

    public Bencoder(byte[] in) {
        this.in = in;
        this.i = 0;
        this.infoHash = new byte[20];
        this.depth = 0;
    }

    private byte[] decodeString() {
        int start = i;
        while (in[i] != ':') i++;

        String lengthStr = new String(in, start, i - start, StandardCharsets.US_ASCII);
        int length = Integer.parseInt(lengthStr);
        i++;

        byte[] out = new byte[length];
        System.arraycopy(in, i, out, 0, length);
        i += length;
        return out;
    }

    private long decodeInt() {
        int start = ++i;
        while (in[i] != 'e') i++;

        String longString = new String(in, start, i - start, StandardCharsets.US_ASCII);
        i++;
        return Long.parseLong(longString);
    }

    private List<Object> decodeList() {
        List<Object> list = new ArrayList<>();
        i++;
        while (in[i] != 'e') {
            list.add(read());
        }
        i++;
        return list;
    }

    private Map<String, Object> decodeMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        i++;
        depth++;

        while (in[i] != 'e') {
            String key = new String(decodeString(), StandardCharsets.US_ASCII);

            int start = i;
            Object value = read();
            int end = i;

            if (key.equals("info") && depth == 1) {
                byte[] bytes = Arrays.copyOfRange(in, start, end);
                setInfoHash(bytes);
            }

            map.put(key, value);
        }
        depth--;
        i++;
        return map;
    }

    public Object read() {
        if (i >= in.length) return null;

        char type = (char) in[i];
        switch (type) {
            case 'i':   return decodeInt();
            case 'l':   return decodeList();
            case 'd':   return decodeMap();
        }

        return decodeString();

    }

    private void setInfoHash(byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] hash = md.digest(bytes);
            System.arraycopy(hash, 0, this.infoHash, 0, 20);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public byte[] getInfoHash() { return this.infoHash; }
}
