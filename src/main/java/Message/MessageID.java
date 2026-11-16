package Message;

public enum MessageID {
    CHOKE(0),
    UNCHOKE(1),
    INTERESTED(2),
    NOT_INTERESTED(3),
    HAVE(4),
    BITFIELD(5),
    REQUEST(6),
    PIECE(7),
    CANCEL(8);

    private final byte id;

    MessageID(int id) {
        this.id = (byte) id;
    }

    public byte getID() {
        return id;
    }
}