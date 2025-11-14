package com.museum.server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

public class MuseumServer {
    private static final int PORT = 8080;
    private Selector selector;
    private ServerSocketChannel serverChannel;
    
    public static void main(String[] args) {
        System.out.println("🎨 Démarrage du Museum Server...");
        new MuseumServer().startServer();
    }
    
    public void startServer() {
        try {
            selector = Selector.open();
            serverChannel = ServerSocketChannel.open();
            serverChannel.bind(new InetSocketAddress(PORT));
            serverChannel.configureBlocking(false);
            serverChannel.register(selector, SelectionKey.OP_ACCEPT);
            
            System.out.println("🎨 Museum Server démarré sur le port " + PORT);
            System.out.println("✅ En attente de connexions client...");
            
            while (true) {
                selector.select();
                Set<SelectionKey> selectedKeys = selector.selectedKeys();
                Iterator<SelectionKey> iter = selectedKeys.iterator();
                
                while (iter.hasNext()) {
                    SelectionKey key = iter.next();
                    
                    if (key.isAcceptable()) {
                        handleAccept(key);
                    }
                    if (key.isReadable()) {
                        handleRead(key);
                    }
                    
                    iter.remove();
                }
            }
        } catch (IOException e) {
            System.err.println("❌ Erreur serveur: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleAccept(SelectionKey key) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        SocketChannel clientChannel = serverChannel.accept();
        clientChannel.configureBlocking(false);
        clientChannel.register(selector, SelectionKey.OP_READ);
        System.out.println("✅ Client connecté: " + clientChannel.getRemoteAddress());
    }
    
    private void handleRead(SelectionKey key) throws IOException {
        SocketChannel clientChannel = (SocketChannel) key.channel();
        ByteBuffer buffer = ByteBuffer.allocate(1024);
        
        try {
            int bytesRead = clientChannel.read(buffer);
            if (bytesRead == -1) {
                System.out.println("🔌 Client déconnecté");
                clientChannel.close();
                return;
            }
            
            buffer.flip();
            String message = new String(buffer.array(), 0, buffer.limit());
            System.out.println("📥 Message reçu: " + message);
            
            // Echo du message
            String response = "🎨 Serveur Museum: Message reçu - " + message;
            ByteBuffer responseBuffer = ByteBuffer.wrap(response.getBytes());
            clientChannel.write(responseBuffer);
            
        } catch (IOException e) {
            System.out.println("❌ Erreur lors de la lecture: " + e.getMessage());
            clientChannel.close();
        }
    }
}
