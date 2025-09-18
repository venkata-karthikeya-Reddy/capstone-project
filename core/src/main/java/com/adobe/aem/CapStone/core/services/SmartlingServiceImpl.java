package com.adobe.aem.CapStone.core.services;
import com.adobe.aem.CapStone.core.config.SmartlingConfig;
import org.apache.commons.io.IOUtils;
import org.apache.http.HttpHost;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.conn.ssl.TrustAllStrategy;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;
import org.json.JSONArray;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.SSLContext;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

@Component(service = SmartlingService.class, immediate = true)
@Designate(ocd = SmartlingConfig.class)
public class SmartlingServiceImpl implements SmartlingService {

    private static final Logger logger = LoggerFactory.getLogger(SmartlingServiceImpl.class);
    
    // Configuration fields
    private String userIdentifier;
    private String userSecret;
    private String authUrl;
    private String projectsApiTemplate;
    private String jobsApiTemplate;
    private int tokenExpiryBuffer;
    private String accountId;
    
    // Token management fields
    private String authToken;
    private Instant tokenExpiryTime;
    private final ReentrantLock tokenLock = new ReentrantLock();

    //Proxy management fields
    private boolean proxyEnabled;
    private String proxyHost;
    private int proxyPort;

    @Activate
    @Modified
    protected void activate(SmartlingConfig config) {
        try {
            this.accountId = Objects.requireNonNull(config.accountId());
            this.userIdentifier = Objects.requireNonNull(config.userIdentifier());
            this.userSecret = Objects.requireNonNull(config.userSecret());
            
            validateUrl(config.apiBaseUrl());
            validateUrl(config.authEndpoint());
            validateUrl(config.projectsEndpoint());
            validateUrl(config.jobsEndpoint());
            
            this.authUrl = config.apiBaseUrl() + config.authEndpoint();
            this.projectsApiTemplate = config.apiBaseUrl() + config.projectsEndpoint();
            this.jobsApiTemplate = config.apiBaseUrl() + config.jobsEndpoint();
            this.tokenExpiryBuffer = config.tokenExpiryBuffer();
            
            this.proxyEnabled=config.proxyEnabled();
            this.proxyHost=config.proxyHost();
            this.proxyPort=config.proxyPort();            
            
            logger.debug("Smartling service activated successfully");
        } catch (Exception e) {
            logger.error("Failed to activate Smartling service", e);
            throw new RuntimeException("Service activation failed");
        }
    }

    @Override
    public String getAuthToken() {
        if (authToken != null && Instant.now().isBefore(tokenExpiryTime)) {
            return authToken;
        }
        
        tokenLock.lock();
        try {
            if (authToken == null || Instant.now().isAfter(tokenExpiryTime)) {
                refreshToken();
            }
            return authToken;
        } finally {
            tokenLock.unlock();
        }
    }

    @Override
    public List<JSONObject> getProjects() {
        try {
            if (this.accountId == null || this.accountId.isEmpty()) {
                throw new IllegalStateException();
            }

            String apiUrl = projectsApiTemplate.replace("{accountId}", this.accountId);
            HttpGet httpGet = new HttpGet(apiUrl);
            
            JSONObject response = executeApiRequest(httpGet);
            return extractItemsFromResponse(response);
        } catch (Exception e) {
            logger.error("Failed to fetch projects", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<JSONObject> getJobs(String projectId) {
        try {
            if (projectId == null || projectId.isEmpty()) {
                throw new IllegalArgumentException();
            }

            String apiUrl = jobsApiTemplate.replace("{projectId}", projectId);
            HttpGet httpGet = new HttpGet(apiUrl);
            
            JSONObject response = executeApiRequest(httpGet);
            return extractItemsFromResponse(response);
        } catch (Exception e) {
            logger.error("Failed to fetch jobs for project {}", projectId, e);
            return Collections.emptyList();
        }
    }

    private void refreshToken() {
        tokenLock.lock();
        try {
            // Double-check locking
            if (authToken != null && Instant.now().isBefore(tokenExpiryTime)) {
                return;
            }

            HttpPost httpPost = new HttpPost(authUrl);
            JSONObject authRequest = new JSONObject();
            authRequest.put("userIdentifier", userIdentifier);
            authRequest.put("userSecret", userSecret);
            
            httpPost.setEntity(new StringEntity(authRequest.toString(), StandardCharsets.UTF_8));
            httpPost.setHeader("Content-type", "application/json");
            
            try (CloseableHttpClient httpClient = createHttpClient();
                 CloseableHttpResponse httpResponse = httpClient.execute(httpPost)) {
                 
                String responseString = IOUtils.toString(httpResponse.getEntity().getContent(), StandardCharsets.UTF_8);
                JSONObject jsonResponse = new JSONObject(responseString);
                
                if (!jsonResponse.has("response")) {
                    logger.error("Invalid auth response format - missing 'response'");
                    throw new IllegalStateException();
                }

                JSONObject responseObj = jsonResponse.getJSONObject("response");
                if (!"SUCCESS".equals(responseObj.optString("code"))) {
                    logger.error("Authentication failed: {}", responseObj.optString("message", "No details"));
                    throw new IllegalStateException();
                }

                JSONObject data = responseObj.getJSONObject("data");
                this.authToken = data.getString("accessToken");
                this.tokenExpiryTime = Instant.now().plusSeconds(data.getInt("expiresIn") - tokenExpiryBuffer);
                logger.debug("Auth token refreshed successfully");
            }
        } catch (Exception e) {
            logger.error("Failed to refresh authentication token", e);
            throw new IllegalStateException();
        } finally {
            tokenLock.unlock();
        }
    }

    private JSONObject executeApiRequest(HttpRequestBase request) {
        try {
            String token = getAuthToken();
            request.setHeader("Authorization", "Bearer " + token);
            request.setHeader("Accept", "application/json");
            
            try (CloseableHttpClient httpClient = createHttpClient();
                 CloseableHttpResponse response = httpClient.execute(request)) {
                 
                String responseString = IOUtils.toString(response.getEntity().getContent(), StandardCharsets.UTF_8);
                int statusCode = response.getStatusLine().getStatusCode();
                
                if (statusCode != 200) {
                    logger.error("API returned status: {}", statusCode);
                    throw new IllegalStateException();
                }
                
                return new JSONObject(responseString);
            }
        } catch (Exception e) {
            logger.error("API request failed for {}", request.getURI(), e);
            throw new IllegalStateException();
        }
    }

    private List<JSONObject> extractItemsFromResponse(JSONObject response) {
        try {
            if (!response.has("response")) {
                logger.error("Invalid API response format - missing 'response'");
                return Collections.emptyList();
            }

            JSONObject responseObj = response.getJSONObject("response");
            if (!"SUCCESS".equals(responseObj.optString("code", "UNKNOWN"))) {
                logger.error("API Error: {}", responseObj.optString("message", "No details"));
                return Collections.emptyList();
            }

            JSONObject data = responseObj.optJSONObject("data");
            if (data == null) {
                return Collections.emptyList();
            }

            JSONArray itemsArray = data.optJSONArray("items");
            if (itemsArray == null) {
                return Collections.emptyList();
            }

            List<JSONObject> items = new ArrayList<>();
            for (int i = 0; i < itemsArray.length(); i++) {
                items.add(itemsArray.getJSONObject(i));
            }
            return items;
        } catch (Exception e) {
            logger.error("Failed to parse API response", e);
            return Collections.emptyList();
        }
    }

    private CloseableHttpClient createHttpClient() {
        try {
        SSLContext sslContext = SSLContextBuilder.create()
            .loadTrustMaterial(null, new TrustAllStrategy())
            .build();
        
        RequestConfig.Builder requestConfigBuilder = RequestConfig.custom()
            .setConnectTimeout(30_000)
            .setSocketTimeout(30_000);

        if (this.proxyEnabled) {
            logger.debug("Using proxy {}:{}", this.proxyHost, this.proxyPort);
            HttpHost proxy = new HttpHost(this.proxyHost, this.proxyPort);
            requestConfigBuilder.setProxy(proxy);
        } else {
            logger.debug("No proxy configured. Making direct API calls.");
        }

        return HttpClients.custom()
            .setSSLSocketFactory(new SSLConnectionSocketFactory(
                sslContext,
                NoopHostnameVerifier.INSTANCE))
            .setDefaultRequestConfig(requestConfigBuilder.build())
            .build();

    } catch (Exception e) {
        logger.error("Failed to create HTTP client", e);
        throw new IllegalStateException();
    }
    }

    private void validateUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            logger.error("URL cannot be null or empty");
            throw new IllegalArgumentException();
        }
    }
}