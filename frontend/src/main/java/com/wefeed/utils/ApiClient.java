package com.wefeed.utils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;

public class ApiClient {
    private static final String BASE_URL = "http://localhost:8080/api";
    private static final HttpClient httpClient = HttpClients.createDefault();
    private static final Gson gson = new Gson();

    public static String get(String endpoint) {
        try {
            HttpGet request = new HttpGet(BASE_URL + endpoint);
            request.setHeader("Content-Type", "application/json");

            return httpClient.execute(request, response -> {
                return EntityUtils.toString(response.getEntity());
            });
        } catch (Exception e) {
            return "{\"error\": \"" + e.getMessage() + "\"}";
        }
    }

    public static String post(String endpoint, Object body) {
        try {
            HttpPost request = new HttpPost(BASE_URL + endpoint);
            request.setHeader("Content-Type", "application/json");
            request.setEntity(new StringEntity(gson.toJson(body)));

            return httpClient.execute(request, response -> {
                return EntityUtils.toString(response.getEntity());
            });
        } catch (Exception e) {
            return "{\"error\": \"" + e.getMessage() + "\"}";
        }
    }

    public static String put(String endpoint, Object body) {
        try {
            HttpPut request = new HttpPut(BASE_URL + endpoint);
            request.setHeader("Content-Type", "application/json");
            request.setEntity(new StringEntity(gson.toJson(body)));

            return httpClient.execute(request, response -> {
                return EntityUtils.toString(response.getEntity());
            });
        } catch (Exception e) {
            return "{\"error\": \"" + e.getMessage() + "\"}";
        }
    }
}
