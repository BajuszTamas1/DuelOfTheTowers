package com.szakdoga.duel_of_the_towers.APPNetworking;

import com.esotericsoftware.kryonet.Client;
import com.szakdoga.duel_of_the_towers.serverkryonet.KryoGameServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.io.IOException;
import java.util.function.Consumer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class ClientHandlerTest {

    private ClientHandler clientHandler;
    private Client mockClient;


    @BeforeEach
    void setUp() {
        clientHandler = new ClientHandler();
        mockClient = mock(Client.class);
        clientHandler.client = mockClient;
    }

    @Test
    void getOpponentUsername() {
        ClientHandler.opponentUsername = "opponent";
        assertEquals("opponent", ClientHandler.getOpponentUsername());
    }

    @Test
    void connect() {
        try {
            clientHandler.connect("ws.duelofthetowers.eu", 54555);
            assertTrue(clientHandler.isConnected);
        } catch (IOException e) {
            fail("Connection failed: " + e.getMessage());
        }
    }

    @Test
    void sendMessage() {
        clientHandler.isConnected = true;
        String messageText = "Hello";

        clientHandler.sendMessage(messageText);

        verify(mockClient).sendTCP(argThat(argument ->
            argument instanceof KryoGameServer.Message &&
                ((KryoGameServer.Message) argument).text.equals(messageText)
        ));

        reset(mockClient);
        clientHandler.isConnected = false;

        clientHandler.sendMessage(messageText);

        verify(mockClient, never()).sendTCP(any(KryoGameServer.Message.class));
    }

    @Test
    void sendReadyMessage() {
        clientHandler.isConnected = true;

        clientHandler.sendReadyMessage(true);

        verify(mockClient).sendTCP(argThat(argument ->
            argument instanceof KryoGameServer.ReadyMessage &&
                ((KryoGameServer.ReadyMessage) argument).isReady
        ));

        reset(mockClient);
        clientHandler.isConnected = false;

        clientHandler.sendReadyMessage(false);

        verify(mockClient, never()).sendTCP(any(KryoGameServer.ReadyMessage.class));
    }

    @Test
    void sendUsername() {
        String username = "testUser";
        clientHandler.isConnected = true;

        clientHandler.sendUsername(username);

        verify(mockClient).sendTCP(argThat(argument ->
            argument instanceof KryoGameServer.UsernameMessage &&
                ((KryoGameServer.UsernameMessage) argument).username.equals(username)
        ));

        reset(mockClient);
        clientHandler.isConnected = false;

        clientHandler.sendUsername(username);

        verify(mockClient, never()).sendTCP(any(KryoGameServer.UsernameMessage.class));
    }

    @Test
    void setMessageConsumer() {
        Consumer<String> mockConsumer = Mockito.mock(Consumer.class);
        clientHandler.setMessageConsumer(mockConsumer);
        assertNotNull(clientHandler.messageConsumer);
    }
}
