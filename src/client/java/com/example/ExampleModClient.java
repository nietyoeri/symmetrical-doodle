package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ExampleModClient implements ClientModInitializer {

    //Initially null, will store the last health value to detect changes
    private Double lastHealth = null; 

    @Override
    public void onInitializeClient() {
        System.out.println("Health mod loaded!");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null) {
                double health = Math.ceil(client.player.getHealth());

                //Send Player Info to esp webserver if health has changed or if the session just started (lastHealth is null)
                if (lastHealth == null || !lastHealth.equals(health)) {
                    lastHealth = health;
                    System.out.println("Player health: " + health);
                    sendHealthToPython(health);
                }
            }
        });
    }

    private void sendHealthToPython(double health) {
    new Thread(() -> {
        try {
            URL url = new URL("http://10.230.40.195/health");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String json = "{\"health\": " + health + "}";
            conn.getOutputStream().write(json.getBytes(StandardCharsets.UTF_8));
            conn.getInputStream().close();

            System.out.println("Sent health: " + health);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }).start();
}
}
