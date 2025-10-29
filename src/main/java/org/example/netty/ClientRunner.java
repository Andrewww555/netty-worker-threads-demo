package org.example.netty;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;

/**
 * Sends POST first, then GET to the server and prints timings.
 */
public class ClientRunner {
    public static void main(String[] args) throws Exception {
        String baseUrl = args.length > 0 ? args[0] : "http://localhost:8080";
        HttpClient client = HttpClient.newHttpClient();

        // POST
        HttpRequest post = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/post"))
                .POST(HttpRequest.BodyPublishers.ofString("payload"))
                .timeout(Duration.ofSeconds(10))
                .build();
        Instant pStart = Instant.now();
        HttpResponse<String> postResp = client.send(post, HttpResponse.BodyHandlers.ofString());
        long postMs = Duration.between(pStart, Instant.now()).toMillis();
        System.out.printf("POST status=%d, took=%d ms, body=%s%n", postResp.statusCode(), postMs, postResp.body());

        // GET
        HttpRequest get = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/get"))
                .GET()
                .timeout(Duration.ofSeconds(10))
                .build();
        Instant gStart = Instant.now();
        HttpResponse<String> getResp = client.send(get, HttpResponse.BodyHandlers.ofString());
        long getMs = Duration.between(gStart, Instant.now()).toMillis();
        System.out.printf("GET status=%d, took=%d ms, body=%s%n", getResp.statusCode(), getMs, getResp.body());
    }
}


