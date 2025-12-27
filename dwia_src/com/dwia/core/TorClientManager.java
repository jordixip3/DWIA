package com.dwia.core;

import okhttp3.*;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.concurrent.TimeUnit;

/**
 * Manages connections to the Dark Web via Tor SOCKS5 proxy.
 * Default Tor proxy is usually at 127.0.0.1:9050
 */
public class TorClientManager {

    private final OkHttpClient client;
    private final String proxyHost;
    private final int proxyPort;

    public TorClientManager(String host, int port) {
        this.proxyHost = host;
        this.proxyPort = port;
        
        // Setup SOCKS Proxy for Tor
        Proxy torProxy = new Proxy(Proxy.Type.SOCKS, new InetSocketAddress(proxyHost, proxyPort));
        
        this.client = new OkHttpClient.Builder()
                .proxy(torProxy)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    public String fetchOnionContent(String url) throws Exception {
        Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; rv:109.0) Gecko/20100101 Firefox/115.0") // Mimic Tor Browser
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new Exception("Unexpected response code: " + response);
            }
            return response.body().string();
        }
    }

    public boolean testConnection() {
        try {
            // Test requesting a clearing site or a known .onion if Tor is up
            // Using check.torproject.org to verify we are using Tor
            String result = fetchOnionContent("https://check.torproject.org/");
            return result.contains("Congratulations. This browser is configured to use Tor.");
        } catch (Exception e) {
            System.err.println("Tor Connection Test Failed: " + e.getMessage());
            return false;
        }
    }
}
