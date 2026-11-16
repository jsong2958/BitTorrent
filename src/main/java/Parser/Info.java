package Parser;

import lombok.Setter;
import lombok.Getter;

@Getter 
@Setter 
public class Info {

    private Integer pieceLength;
    private byte[][] pieces;
    private String name;
    private int length;
    private byte[] infoHash;

    public Info() {
        this.pieces = new byte[length][20];
        this.pieceLength = null;
        this.infoHash = new byte[20];
    }

    @Override 
    public String toString() {
        return "pieceLength: " + this.pieceLength + "\nname: " + this.name + "\nlength: " + length;
    }

}
