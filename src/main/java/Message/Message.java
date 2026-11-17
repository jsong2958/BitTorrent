package Message;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class Message {
    MessageID id;
    byte[] payload;

    public Message(InputStream in) throws IOException {
        int length = 0;
        byte[] lengthBuffer = in.readNBytes(4);
        for (int i = 0; i < 4; i++) {
            length = (length << 8) | (lengthBuffer[i] & 0xFF);
        }

        if (length == 0) {
            return;
        }
        
        MessageID id = MessageID.fromID((byte) in.read());

        byte[] payloadBytes = in.readNBytes(length);
        byte[] payload = new byte[length];
        System.arraycopy(payloadBytes, 0, payload, 0, length);

        this.id = id;
        this.payload = payload;
    }

    public byte[] build() {
        int length = payload.length + 1;
        
        byte[] buffer = new byte[4+length];
        ByteBuffer.wrap(buffer).putInt(length);

        buffer[4] = id.getID();

        System.arraycopy(payload, 0, buffer, 5, payload.length);

        return buffer;
    }
}
