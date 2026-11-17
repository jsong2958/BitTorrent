package p2p;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.logging.Logger;

import Client.Client;
import Parser.Info;
import Peer.Peer;
import TorrentFile.TorrentFile;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter 
public class p2p {
    TorrentFile torrent;
    private static final Logger LOGGER = Logger.getLogger(p2p.class.getName());

    public p2p(TorrentFile torrent) { this.torrent = torrent; }

    public void startWorker(Peer peer, ArrayBlockingQueue<PieceWork> workQueue, SynchronousQueue<PieceResult> results) {
        Client client = new Client(peer, torrent.getInfo().getInfoHash(), torrent.getPeerID());
        LOGGER.info("Completed handshake with " + new String(peer.getIp(), StandardCharsets.UTF_8) + "\n");

        

    }

    public byte[] download() {
        System.out.println("Starting download for " + torrent.getInfo().getName());

        Info info = torrent.getInfo();

        ArrayBlockingQueue<PieceWork> workQueue = new ArrayBlockingQueue<>(info.getPieceLength());
        SynchronousQueue<PieceResult> results = new SynchronousQueue<>();

        byte[][] pieces = info.getPieces();
        for (int i = 0; i < info.getPieceLength(); i++) {
            try {
                workQueue.put(new PieceWork(i, pieces[i], 0));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        for (Peer peer : torrent.getPeers()) {
            
        }


        return null;
    }

    public static record PieceWork(int index, byte[] hash, int length) {}
    public static record PieceResult(int index, byte[] buffer) {}
}
