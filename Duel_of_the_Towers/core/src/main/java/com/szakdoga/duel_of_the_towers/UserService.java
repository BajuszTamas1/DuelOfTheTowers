package com.szakdoga.duel_of_the_towers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.net.HttpRequestBuilder;
public class UserService {
    public void loginUser(String username, String password, Net.HttpResponseListener listener) {
        String platform = UserSession.getPlatform();
        if (Gdx.net != null) {
            HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
            Net.HttpRequest request = requestBuilder.newRequest()
                .method(Net.HttpMethods.POST)
                .url("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/users/login")
                .header("Content-Type", "application/json")
                .content("{\"username\":\"" + username + "\", \"password\":\"" + password + "\", \"platform\":\"" + platform + "\"}")
                .build();
            Gdx.net.sendHttpRequest(request, listener);
        } else {
            listener.failed(new Exception("Gdx.net is not initialized"));
        }
    }

    public void registerUser(String username, String password, Net.HttpResponseListener listener) {
        String platform = UserSession.getPlatform();
        if (Gdx.net != null) {
            HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
            Net.HttpRequest request = requestBuilder.newRequest()
                .method(Net.HttpMethods.POST)
                .url("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/users/register")
                .header("Content-Type", "application/json")
                .content("{\"username\":\"" + username + "\", \"password\":\"" + password + "\", \"platform\":\"" + platform + "\"}")
                .build();
            Gdx.net.sendHttpRequest(request, listener);
        } else {
            listener.failed(new Exception("Gdx.net is not initialized"));
        }
    }

    public void addLeaderboardEntry(String username, String platform, String difficulty, Long time, Net.HttpResponseListener listener) {
        if (Gdx.net != null) {
            HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
            Net.HttpRequest request = requestBuilder.newRequest()
                .method(Net.HttpMethods.POST)
                .url("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/leaderboard/add")
                .header("Content-Type", "application/json")
                .content("{\"username\":\"" + username + "\", \"platform\":\"" + platform + "\", \"difficulty\":\"" + difficulty + "\", \"time\":\"" + time + "\"}")
                .build();
            Gdx.net.sendHttpRequest(request, listener);
        } else {
            listener.failed(new Exception("Gdx.net is not initialized"));
        }
    }

    public void getAllLeaderboardEntries(Net.HttpResponseListener listener) {
        if (Gdx.net != null) {
            HttpRequestBuilder requestBuilder = new HttpRequestBuilder();
            Net.HttpRequest request = requestBuilder.newRequest()
                .method(Net.HttpMethods.GET)
                .url("https://p2uapy1nu7.execute-api.eu-north-1.amazonaws.com/prod/api/leaderboard/all")
                .build();
            Gdx.net.sendHttpRequest(request, listener);
        } else {
            listener.failed(new Exception("Gdx.net is not initialized"));
        }
    }
}
