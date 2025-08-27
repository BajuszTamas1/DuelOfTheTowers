package com.szakdoga.duel_of_the_towers.serverkryonet;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;

import java.io.IOException;


public class KryoGameServer {
    private static final int TCP_PORT = 54555;
    private static final int UDP_PORT = 54777;
    private final Server kryoServer;
    private Connection player1;
    private Connection player2;
    private boolean player1Ready = false;
    private boolean player2Ready = false;

    public KryoGameServer() {
        kryoServer = new Server();
    }

    public static void main(String[] args) {
        try {
            KryoGameServer server = new KryoGameServer();
            server.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void start() throws IOException {
        kryoServer.getKryo().register(Message.class);
        kryoServer.getKryo().register(ReadyMessage.class);
        kryoServer.getKryo().register(UsernameMessage.class);

        kryoServer.addListener(new Listener() {
            @Override
            public void connected(Connection connection) {
                System.out.println("Client connected: " + connection.getID());
                if (player1 == null) {
                    player1 = connection;
                    System.out.println("Player 1 connected.");
                } else if (player2 == null) {
                    player2 = connection;
                    System.out.println("Player 2 connected.");
                } else {
                    System.out.println("Server is full. Disconnecting client: " + connection.getID());
                    connection.close();
                }
            }

            @Override
            public void disconnected(Connection connection) {
                System.out.println("Client disconnected: " + connection.getID());
                if (connection == player1) {
                    player1 = null;
                    player1Ready = false;
                } else if (connection == player2) {
                    player2 = null;
                    player2Ready = false;
                }
            }

            @Override
            public void received(Connection connection, Object object) {
                handleKryoMessage(connection, object);
            }
        });

        kryoServer.bind(TCP_PORT, UDP_PORT);
        kryoServer.start();
    }

    private void handleKryoMessage(Connection connection, Object object) {
        if (object instanceof ReadyMessage readyMessage) {
            if (connection == player1) {
                player1Ready = readyMessage.isReady;
            } else if (connection == player2) {
                player2Ready = readyMessage.isReady;
            }

            if (player1Ready && player2Ready) {
                System.out.println("Both players are ready. Starting the game...");
                if (player1 != null) player1.sendTCP(new ReadyMessage(true));
                if (player2 != null) player2.sendTCP(new ReadyMessage(true));
            }
        } else if (object instanceof Message) {
            if (connection == player1 && player2 != null) {
                player2.sendTCP(object);
            } else if (connection == player2 && player1 != null) {
                player1.sendTCP(object);
            }
        }
        if (object instanceof UsernameMessage usernameMessage) {
            if (connection == player1 && player2 != null) {
                player2.sendTCP(usernameMessage);
            } else if (connection == player2 && player1 != null) {
                player1.sendTCP(usernameMessage);
            }
        }
    }


    public static class Message {
        public String text;

        public Message() {
        }

        public Message(String text) {
            this.text = text;
        }
    }

    public static class ReadyMessage {
        public boolean isReady;

        public ReadyMessage() {
        }

        public ReadyMessage(boolean isReady) {
            this.isReady = isReady;
        }
    }

    public static class UsernameMessage {
        public String username;

        public UsernameMessage() {
        }

        public UsernameMessage(String username) {
            this.username = username;
        }
    }
}
