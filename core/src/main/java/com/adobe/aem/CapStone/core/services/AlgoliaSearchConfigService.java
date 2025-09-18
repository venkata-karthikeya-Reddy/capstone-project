package com.adobe.aem.CapStone.core.services;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.CapStone.core.config.AlgoliaSearchConfig;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

@Component(service = AlgoliaSearchConfigService.class, immediate = true)
@Designate(ocd = AlgoliaSearchConfig.class)
public class AlgoliaSearchConfigService {

    private static final Logger LOG = LoggerFactory.getLogger(AlgoliaSearchConfigService.class);

    private String apiUrl;
    private String apiKey;
    private String appId;

    @Activate
    @Modified
    protected void activate(AlgoliaSearchConfig config) {
        this.apiUrl = config.apiUrl();
        this.apiKey = config.apiKey();
        this.appId = config.appId();
        LOG.info("AlgoliaSearchService activated - URL: {}, AppID: {}", apiUrl, appId);
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getAppId() {
        return appId;
    }

    public String performSearch(String query, String[] facets, String indexName) {
        String searchQuery = (query == null || query.trim().isEmpty()) ? "" : query;

        String facetsJson = String.join("\", \"", facets);
        String jsonBody = String.format("{\n" +
                "  \"requests\": [\n" +
                "    {\n" +
                "      \"indexName\": \"%s\",\n" +
                "      \"facets\": [\"%s\"],\n" +
                "      \"highlightPostTag\": \"ais-highlight\",\n" +
                "      \"highlightPreTag\": \"ais-highlight\",\n" +
                "      \"hitsPerPage\": 50,\n" +
                "      \"maxValuesPerFacet\": 10,\n" +
                "      \"page\": 0,\n" +
                "      \"query\": \"%s\"\n" +
                "    }\n" +
                "  ]\n" +
                "}", indexName, facetsJson, searchQuery);

        try {
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("x-algolia-api-key", apiKey);
            conn.setRequestProperty("x-algolia-application-id", appId);
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonBody.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int status = conn.getResponseCode();
            LOG.info("Algolia API response status: {}", status);

            StringBuilder responseContent = new StringBuilder();
            try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"))) {
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    responseContent.append(inputLine);
                }
            }

            return responseContent.toString();

        } catch (IOException e) {
            LOG.error("Error during Algolia API call", e);
            return "{\"error\": \"API call failed\"}";
        }
    }

}
