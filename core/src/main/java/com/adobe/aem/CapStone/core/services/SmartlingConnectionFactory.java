package com.adobe.aem.CapStone.core.services;

import org.apache.http.HttpHost;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustAllStrategy;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;

import javax.net.ssl.SSLContext;

public class SmartlingConnectionFactory {

    private final boolean proxyEnabled;
    private final String proxyHost;
    private final int proxyPort;

    public SmartlingConnectionFactory(boolean proxyEnabled, String proxyHost, int proxyPort) {
        this.proxyEnabled = proxyEnabled;
        this.proxyHost = proxyHost;
        this.proxyPort = proxyPort;
    }

    public CloseableHttpClient createHttpClient() {
        try {
            SSLContext sslContext = SSLContextBuilder.create()
                    .loadTrustMaterial(null, new TrustAllStrategy())
                    .build();

            RequestConfig.Builder requestConfigBuilder = RequestConfig.custom()
                    .setConnectTimeout(30_000)
                    .setSocketTimeout(30_000);

            if (proxyEnabled) {
                requestConfigBuilder.setProxy(new HttpHost(proxyHost, proxyPort));
            }

            return HttpClients.custom()
                    .setSSLSocketFactory(new SSLConnectionSocketFactory(
                            sslContext,
                            NoopHostnameVerifier.INSTANCE))
                    .setDefaultRequestConfig(requestConfigBuilder.build())
                    .build();

        } catch (Exception e) {
            throw new IllegalStateException("Failed to create proxy-aware HTTP client", e);
        }
    }
}
