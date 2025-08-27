package com.szakdoga.duel_of_the_towers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class UserServiceTest {

    private UserService userService;
    private UserSession userSession;

    @BeforeEach
    public void setUp() {
        userService = new UserService();
        userSession = new UserSession();
        userSession.setPlatform("testPlatform");
    }

    @Test
    void loginUserCorrectParams() {
        Gdx.net = mock(Net.class);
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);

        userService.loginUser("testUser", "testPass", listener);

        ArgumentCaptor<Net.HttpRequest> requestCaptor = ArgumentCaptor.forClass(Net.HttpRequest.class);
        verify(Gdx.net).sendHttpRequest(requestCaptor.capture(), eq(listener));

        Net.HttpRequest capturedRequest = requestCaptor.getValue();
        assertEquals(Net.HttpMethods.POST, capturedRequest.getMethod());
        assertEquals("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/users/login", capturedRequest.getUrl());
        assertEquals("application/json", capturedRequest.getHeaders().get("Content-Type"));
        assertTrue(capturedRequest.getContent().contains("\"username\":\"testUser\""));
        assertTrue(capturedRequest.getContent().contains("\"password\":\"testPass\""));
        assertTrue(capturedRequest.getContent().contains("\"platform\":\"testPlatform\""));
    }

    @Test
    void loginUserWithIncorrectParams(){
        Gdx.net = mock(Net.class);
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);
        userSession.setPlatform("");
        userService.loginUser("", "", listener);

        ArgumentCaptor<Net.HttpRequest> requestCaptor = ArgumentCaptor.forClass(Net.HttpRequest.class);
        verify(Gdx.net).sendHttpRequest(requestCaptor.capture(), eq(listener));

        Net.HttpRequest capturedRequest = requestCaptor.getValue();
        assertEquals(Net.HttpMethods.POST, capturedRequest.getMethod());
        assertEquals("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/users/login", capturedRequest.getUrl());
        assertEquals("application/json", capturedRequest.getHeaders().get("Content-Type"));
        assertTrue(capturedRequest.getContent().contains("\"username\":\"\""));
        assertTrue(capturedRequest.getContent().contains("\"password\":\"\""));
        assertTrue(capturedRequest.getContent().contains("\"platform\":\"\""));
    }

    @Test
    void registerUserWithCorrectParams() {
        Gdx.net = mock(Net.class);
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);

        userService.registerUser("testUser", "testPass", listener);

        ArgumentCaptor<Net.HttpRequest> requestCaptor = ArgumentCaptor.forClass(Net.HttpRequest.class);
        verify(Gdx.net).sendHttpRequest(requestCaptor.capture(), eq(listener));

        Net.HttpRequest capturedRequest = requestCaptor.getValue();
        assertEquals(Net.HttpMethods.POST, capturedRequest.getMethod());
        assertEquals("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/users/register", capturedRequest.getUrl());
        assertEquals("application/json", capturedRequest.getHeaders().get("Content-Type"));
        assertTrue(capturedRequest.getContent().contains("\"username\":\"testUser\""));
        assertTrue(capturedRequest.getContent().contains("\"password\":\"testPass\""));
        assertTrue(capturedRequest.getContent().contains("\"platform\":\"testPlatform\""));
    }

    @Test
    void registerUserWithIncorrectParams(){
        Gdx.net = mock(Net.class);
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);
        userSession.setPlatform("");
        userService.registerUser("", "", listener);

        ArgumentCaptor<Net.HttpRequest> requestCaptor = ArgumentCaptor.forClass(Net.HttpRequest.class);
        verify(Gdx.net).sendHttpRequest(requestCaptor.capture(), eq(listener));

        Net.HttpRequest capturedRequest = requestCaptor.getValue();
        assertEquals(Net.HttpMethods.POST, capturedRequest.getMethod());
        assertEquals("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/users/register", capturedRequest.getUrl());
        assertEquals("application/json", capturedRequest.getHeaders().get("Content-Type"));
        assertTrue(capturedRequest.getContent().contains("\"username\":\"\""));
        assertTrue(capturedRequest.getContent().contains("\"password\":\"\""));
        assertTrue(capturedRequest.getContent().contains("\"platform\":\"\""));
    }

    @Test
    void addLeaderboardEntryWithCorrectParams() {
        Gdx.net = mock(Net.class);
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);

        userService.addLeaderboardEntry("testUser", "testPlatform", "easy", 12345L, listener);

        verify(Gdx.net).sendHttpRequest(argThat(request ->
            request.getMethod().equals(Net.HttpMethods.POST) &&
                request.getUrl().equals("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/leaderboard/add") &&
                request.getHeaders().get("Content-Type").equals("application/json") &&
                request.getContent().contains("\"username\":\"testUser\"") &&
                request.getContent().contains("\"platform\":\"testPlatform\"") &&
                request.getContent().contains("\"difficulty\":\"easy\"") &&
                request.getContent().contains("\"time\":\"12345\"")
        ), eq(listener));
    }

    @Test
    void addLeaderboardEntryWithIncorrectParams(){
        Gdx.net = mock(Net.class);
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);

        userService.addLeaderboardEntry("", "", "", 0L, listener);

        verify(Gdx.net).sendHttpRequest(argThat(request ->
            request.getMethod().equals(Net.HttpMethods.POST) &&
                request.getUrl().equals("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/leaderboard/add") &&
                request.getHeaders().get("Content-Type").equals("application/json") &&
                request.getContent().contains("\"username\":\"\"") &&
                request.getContent().contains("\"platform\":\"\"") &&
                request.getContent().contains("\"difficulty\":\"\"") &&
                request.getContent().contains("\"time\":\"0\"")
        ), eq(listener));
    }

    @Test
    void getAllLeaderboardEntriesWithCorrectParams() {
        Gdx.net = mock(Net.class);
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);

        userService.getAllLeaderboardEntries(listener);

        verify(Gdx.net).sendHttpRequest(argThat(request ->
            request.getMethod().equals(Net.HttpMethods.GET) &&
                request.getUrl().equals("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/leaderboard/all")
        ), eq(listener));
    }

    @Test
    void getAllLeaderboardEntriesWithIncorrectParams(){
        Gdx.net = mock(Net.class);
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);

        userService.getAllLeaderboardEntries(listener);

        verify(Gdx.net).sendHttpRequest(argThat(request ->
            request.getMethod().equals(Net.HttpMethods.GET) &&
                request.getUrl().equals("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/leaderboard/all")
        ), eq(listener));
    }

    @Test
    void getAllLeaderboardEntriesHandlesNullGdxNet() {
        Gdx.net = null;
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);

        userService.getAllLeaderboardEntries(listener);

        verify(listener).failed(argThat(exception ->
            exception instanceof Exception && exception.getMessage().equals("Gdx.net is not initialized")
        ));
    }

    @Test
    void registerUserHandlesNullGdxNet() {
        Gdx.net = null;
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);

        userService.registerUser("testUser", "testPass", listener);

        verify(listener).failed(argThat(exception ->
            exception instanceof Exception && exception.getMessage().equals("Gdx.net is not initialized")
        ));
    }

    @Test
    void loginUserHandlesNullGdxNet() {
        Gdx.net = null;
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);

        userService.loginUser("testUser", "testPass", listener);

        verify(listener).failed(argThat(exception ->
            exception instanceof Exception && exception.getMessage().equals("Gdx.net is not initialized")
        ));
    }

    @Test
    void addLeaderboardEntryHandlesNullGdxNet() {
        Gdx.net = null;
        Net.HttpResponseListener listener = mock(Net.HttpResponseListener.class);

        userService.addLeaderboardEntry("testUser", "testPlatform", "easy", 12345L, listener);

        verify(listener).failed(argThat(exception ->
            exception instanceof Exception && exception.getMessage().equals("Gdx.net is not initialized")
        ));
    }
}
