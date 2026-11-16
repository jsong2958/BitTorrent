package Message;

import java.nio.ByteBuffer;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class Message {
    MessageID id;
    byte[] payload;

    public Message() {
        this.id = null;
        this.payload = null;
    }

    public byte[] build() {
        int length = payload.length + 1;
        
        byte[] buffer = new byte[4+length];
        ByteBuffer.wrap(buffer).putInt(length);

        buffer[4] = id.getID();

        System.arraycopy(payload, 0, buffer, 5, payload.length);

        return buffer;
    }

    public void read() {
        
    }

}
