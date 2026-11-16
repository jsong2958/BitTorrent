package Client;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import Peer.Peer;

public class Client {
    Peer peer;
    byte[] peerID;
    byte[] infoHash;
    Socket connection;

    public Client(Peer peer, byte[] peerID, byte[] infoHash) {
        Socket socket = new Socket();
        
        try {
            InetAddress ip = InetAddress.getByAddress(peer.getIp());
            socket.connect(
                new InetSocketAddress(ip, peer.getPort()),
                3000
            );
            

        } catch (SocketTimeoutException e) {
            return;
        } catch (UnknownHostException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
    
}
