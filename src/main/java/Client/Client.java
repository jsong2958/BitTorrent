package Client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Arrays;

import Handshake.Handshake;
import Peer.Peer;

public class Client {
    Socket socket;
    boolean choked;
    byte[] bitfield;
    Peer peer;
    byte[] peerID;
    byte[] infoHash;

    public Client(Peer peer, byte[] infoHash, byte[] peerID) {
        Socket socket = new Socket();
        
        try {

            socket.connect(
                new InetSocketAddress(
                    InetAddress.getByAddress(peer.getIp()), 
                    peer.getPort()),
                3000
            );

            completeHandshake(socket, infoHash, peerID);


        } catch (IOException e) {
            e.printStackTrace();
            return;
        } 
    }

    public void completeHandshake(Socket socket, byte[] infoHash, byte[] peerID) throws IOException {
        OutputStream out = socket.getOutputStream();
        InputStream in = socket.getInputStream();

        byte[] request = Handshake.build(infoHash, peerID);
        out.write(request); out.flush();

        byte[] response = in.readNBytes(Handshake.HANDSHAKE_LENGTH);
        if (response.length != Handshake.HANDSHAKE_LENGTH) {
            throw new IOException("Info hash mismatch");
        }

        if (!Handshake.validateInfoHash(request, response)) {
            throw new IOException("Info hash mismatch");
        }
    }
}
