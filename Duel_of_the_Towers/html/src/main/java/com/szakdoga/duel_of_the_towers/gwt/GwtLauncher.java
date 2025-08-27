package com.szakdoga.duel_of_the_towers.gwt;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.backends.gwt.GwtApplication;
import com.badlogic.gdx.backends.gwt.GwtApplicationConfiguration;
import com.szakdoga.duel_of_the_towers.Main;
import com.szakdoga.duel_of_the_towers.UserService;

public class GwtLauncher extends GwtApplication {
    @Override
    public GwtApplicationConfiguration getConfig () {
        return new GwtApplicationConfiguration(1280, 720);
    }

    @Override
    public ApplicationListener createApplicationListener () {
        UserService userService = new UserService();
        userService.registerUser("testUser", "testPassword", "web", new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                System.out.println("Response: " + httpResponse.getResultAsString());
            }

            @Override
            public void failed(Throwable t) {
                System.out.println("Request failed: " + t.getMessage());
            }

            @Override
            public void cancelled() {
                System.out.println("Request cancelled");
            }
        });
        return new Main("web");
    }
}
