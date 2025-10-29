package org.example.netty;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Multithreaded client that repeatedly sends POST then GET to demonstrate server behavior.
 * Args: [baseUrl] [threads] [iterations]
 */
public class LoadClient {
    public static void main(String[] args) throws Exception {
        String baseUrl = args.length > 0 ? args[0] : "http://localhost:8080";
        int threads = args.length > 1 ? Integer.parseInt(args[1]) : 1;
        int iterations = args.length > 2 ? Integer.parseInt(args[2]) : 5;

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);
        List<Runnable> tasks = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            tasks.add(() -> {
                try {
                    HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
                    for (int i = 0; i < iterations; i++) {
                        sendPost(client, baseUrl);
                        sendGet(client, baseUrl);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    latch.countDown();
                }
            });
        }
        tasks.forEach(pool::submit);
        latch.await();
        pool.shutdown();
        System.out.println("Load client finished.");
    }

    private static void sendPost(HttpClient client, String baseUrl) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/post"))
                .timeout(Duration.ofSeconds(10))
                .version(HttpClient.Version.HTTP_1_1)
                .POST(HttpRequest.BodyPublishers.ofString("payload"))
                .build();
        long start = System.currentTimeMillis();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        long took = System.currentTimeMillis() - start;
        System.out.printf("[POST] status=%d took=%d ms\n", resp.statusCode(), took);
    }

    private static void sendGet(HttpClient client, String baseUrl) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/get"))
                .timeout(Duration.ofSeconds(10))
                .version(HttpClient.Version.HTTP_1_1)
                .GET()
                .build();
        long start = System.currentTimeMillis();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        long took = System.currentTimeMillis() - start;
        System.out.printf("[GET ] status=%d took=%d ms\n", resp.statusCode(), took);
    }
}


