package com.szakdoga.duel_of_the_towers.WEBNetworking;

import com.szakdoga.duel_of_the_towers.Screens.ReadyScreen;
import com.szakdoga.duel_of_the_towers.UserSession;
import elemental2.dom.*;

import java.util.function.Consumer;

public class GwtClient {
    static boolean isGameReady = false;
    static String opponentUsername;
    private static String key;
    WebSocket webSocket;
    boolean isConnected = false;
    private Consumer<String> messageConsumer;
    public static String getOpponentUsername() {
        return opponentUsername;
    }

    public static boolean isGameReady() {
        return isGameReady;
    }

    public void start(String serverUrl) {
        webSocket = new WebSocket(serverUrl);

        webSocket.onopen = event -> isConnected = true;

        webSocket.onmessage = event -> {
            MessageEvent messageEvent = event;
            String message = (String) messageEvent.data;

            if (messageConsumer != null) {
                messageConsumer.accept(message);
            }

            if (message.startsWith("READY:")) {
                isGameReady = Boolean.parseBoolean(message.substring(6));
            } else if (message.startsWith("USERNAME:")) {
                opponentUsername = message.substring(9);
                ReadyScreen.opponentUsername = opponentUsername;
                sendUsername(UserSession.getLoggedInUser());
            } else if(message.startsWith("KEY:")){
                key = message.substring(4);
            }
        };

        webSocket.onerror = event -> DomGlobal.console.error("WebSocket error occurred");

        webSocket.onclose = event -> isConnected = false;
    }

    public void sendMessage(String message) {
        if (isWebSocketOpen()) {
            webSocket.send(message);
        }
    }

    public boolean isWebSocketOpen(){
        return isConnected && webSocket.readyState == WebSocket.OPEN;
    }

    public void sendReadyMessage(boolean isReady) {
        sendMessage("READY:" + isReady);
    }

    public void sendUsername(String username) {
        sendMessage("USERNAME:" + username);
    }

    public void sendKey(String key){
        sendMessage("KEY:" + key);
    }

    public void setMessageConsumer(Consumer<String> messageConsumer) {
        this.messageConsumer = messageConsumer;
    }

}
