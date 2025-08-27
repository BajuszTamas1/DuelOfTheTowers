package com.szakdoga.duel_of_the_towers.APPNetworking;

import com.esotericsoftware.kryonet.Client;
import com.szakdoga.duel_of_the_towers.Screens.ReadyScreen;
import com.szakdoga.duel_of_the_towers.UserSession;
import com.szakdoga.duel_of_the_towers.serverkryonet.KryoGameServer;

import java.io.IOException;
import java.util.function.Consumer;

public class ClientHandler {
    static String opponentUsername;
    Client client;
    boolean isConnected = false;
    boolean isGameReady = false;
    Consumer<String> messageConsumer;

    public ClientHandler() {
        client = new Client();
        client.getKryo().register(KryoGameServer.Message.class);
        client.getKryo().register(KryoGameServer.ReadyMessage.class);
        client.getKryo().register(KryoGameServer.UsernameMessage.class);

        client.addListener(new com.esotericsoftware.kryonet.Listener() {
            @Override
            public void received(com.esotericsoftware.kryonet.Connection connection, Object object) {
                if (object instanceof KryoGameServer.Message message) {
                    if (messageConsumer != null) {
                        messageConsumer.accept(message.text);
                    }
                } else if (object instanceof KryoGameServer.ReadyMessage readyMessage) {
                    isGameReady = readyMessage.isReady;
                }
                if (object instanceof KryoGameServer.UsernameMessage usernameMessage) {
                    opponentUsername = usernameMessage.username;
                    ReadyScreen.opponentUsername = usernameMessage.username;
                    sendUsername(UserSession.getLoggedInUser());
                }
            }
        });
    }

    public static String getOpponentUsername() {
        return opponentUsername;
    }

    public void connect(String ip, int port) throws IOException {
        client.start();
        client.connect(100000000, ip, port, 54777);
        isConnected = true;
    }

    public void sendMessage(String text) {
        if (isConnected) {
            KryoGameServer.Message message = new KryoGameServer.Message(text);
            client.sendTCP(message);
        } else {
            System.out.println("Not connected to server. Cannot send message.");
        }
    }

    public void sendReadyMessage(boolean isReady) {
        if (isConnected) {
            KryoGameServer.ReadyMessage readyMessage = new KryoGameServer.ReadyMessage(isReady);
            client.sendTCP(readyMessage);
        }
    }

    public void sendUsername(String username) {
        if (isConnected) {
            KryoGameServer.UsernameMessage usernameMessage = new KryoGameServer.UsernameMessage(username);
            client.sendTCP(usernameMessage);
        }
    }

    public void setMessageConsumer(Consumer<String> messageConsumer) {
        this.messageConsumer = messageConsumer;
    }

    public boolean isGameReady() {
        return isGameReady;
    }
}
