package com.szakdoga.duel_of_the_towers.serverwss;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.DefaultSSLWebSocketServerFactory;
import org.java_websocket.server.WebSocketServer;

import javax.net.ssl.SSLContext;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.security.KeyStore;
import javax.net.ssl.KeyManagerFactory;

public class WssGameServer {
    private static final int WSS_PORT = 8088;
    private static WebSocketServer secureWebSocketServer;
    private WebSocket player1WS;
    private WebSocket player2WS;
    private boolean player1Ready = false;
    private boolean player2Ready = false;

    public WssGameServer() {
        initializeWebSocketServer();
    }

    public static void main(String[] args) {
        WssGameServer server = new WssGameServer();
        try {
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start the server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void initializeWebSocketServer() {
        try {
            SSLContext sslContext = createSSLContext("keystore.p12", "dottpass");
            secureWebSocketServer = createWebSocketServer(sslContext);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private SSLContext createSSLContext(String keystorePath, String keystorePassword) throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (FileInputStream fis = new FileInputStream(
            getClass().getClassLoader().getResource(keystorePath).getFile())) {
            keyStore.load(fis, keystorePassword.toCharArray());
        }
        KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagerFactory.init(keyStore, keystorePassword.toCharArray());

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(keyManagerFactory.getKeyManagers(), null, null);

        return sslContext;
    }

    private WebSocketServer createWebSocketServer(SSLContext sslContext) {
        WebSocketServer server = new WebSocketServer(new InetSocketAddress("0.0.0.0", WSS_PORT)) {
            @Override
            public void onOpen(WebSocket conn, ClientHandshake handshake) {
                System.out.println("Secure WebSocket connected: " + conn.getRemoteSocketAddress());
                handleConnection(conn);
            }

            @Override
            public void onClose(WebSocket conn, int code, String reason, boolean remote) {
                System.out.println("Secure WebSocket disconnected: " + conn.getRemoteSocketAddress());
                handleDisconnection(conn);
            }

            @Override
            public void onMessage(WebSocket conn, String message) {
                System.out.println("Secure WebSocket message received: " + message);
                handleWebSocketMessage(conn, message);
            }

            @Override
            public void onError(WebSocket conn, Exception ex) {
                System.err.println("Secure WebSocket error: " + ex.getMessage());
                ex.printStackTrace();
            }

            @Override
            public void onStart() {
                System.out.println("Secure WebSocket server started on port " + WSS_PORT);
            }
        };
        server.setWebSocketFactory(new DefaultSSLWebSocketServerFactory(sslContext));
        return server;
    }

    public void start() throws IOException {
        secureWebSocketServer.start();
    }

    private void handleConnection(WebSocket conn) {
        if (player1WS == null) {
            player1WS = conn;
            System.out.println("WebSocket Player 1 connected.");
        } else if (player2WS == null) {
            player2WS = conn;
            System.out.println("WebSocket Player 2 connected.");
        } else {
            System.out.println("WebSocket server is full. Disconnecting client: " + conn.getRemoteSocketAddress());
            conn.close();
        }
    }

    private void handleDisconnection(WebSocket conn) {
        if (conn == player1WS) {
            player1WS = null;
            player1Ready = false;
        } else if (conn == player2WS) {
            player2WS = null;
            player2Ready = false;
        }
    }

    private void handleWebSocketMessage(WebSocket connection, String message) {
        if (message.startsWith("READY:")) {
            handleReadyMessage(connection, message);
        } else if (message.startsWith("MESSAGE:")) {
            handleTextMessage(connection, message);
        } else if (message.startsWith("USERNAME:")) {
            handleUsernameMessage(connection, message);
        } else if (message.startsWith("KEY:")) {
            handleKeyMessage(connection, message);
        }
    }

    private void handleReadyMessage(WebSocket connection, String message) {
        boolean isReady = Boolean.parseBoolean(message.substring(6));
        if (connection == player1WS) {
            player1Ready = isReady;
        } else if (connection == player2WS) {
            player2Ready = isReady;
        }

        if (player1Ready && player2Ready) {
            System.out.println("Both players are ready. Starting the game...");
            if (player1WS != null && player2WS != null) {
                player1WS.send("READY:true");
                player2WS.send("READY:true");
            }
        }
    }

    private void handleTextMessage(WebSocket connection, String message) {
        if (connection == player1WS && player2WS != null) {
            player2WS.send(message);
        } else if (connection == player2WS && player1WS != null) {
            player1WS.send(message);
        }
    }

    private void handleUsernameMessage(WebSocket connection, String message) {
        if (connection == player1WS && player2WS != null) {
            player2WS.send(message);
        } else if (connection == player2WS && player1WS != null) {
            player1WS.send(message);
        }
    }

    private void handleKeyMessage(WebSocket connection, String message) {
        if (connection == player1WS && player2WS != null) {
            player2WS.send(message);
        } else if (connection == player2WS && player1WS != null) {
            player1WS.send(message);
        }
    }
}
