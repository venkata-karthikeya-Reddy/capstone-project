package com.adobe.aem.CapStone.core.servlets;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.json.JSONException;
import org.json.JSONObject;
import javax.jcr.*;
import javax.jcr.query.QueryManager;
import javax.servlet.ServletException;

import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.jcr.query.Query;
import javax.jcr.query.QueryResult;

@SlingServletPaths(value = "/bin/kalturaQuery")
public class KalturaQueryServlet extends SlingSafeMethodsServlet {

    private static final Logger LOG = LoggerFactory.getLogger(KalturaQueryServlet.class);

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws ServletException, IOException {
        // Get the current session from the JCR repository
        Session session = request.getResourceResolver().adaptTo(Session.class);

        if (session == null) {
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("JCR session not available");
            return;
        }

        try {
            // JCR-SQL2 Query
            String sql2Query = "SELECT * FROM [nt:unstructured] WHERE ISDESCENDANTNODE([/content/mysite/content/CapStone/us/en]) AND [kalturaVideoId] IS NOT NULL LIMIT -1";
            
            // Create the query
            QueryManager queryManager = session.getWorkspace().getQueryManager();
            Query query = queryManager.createQuery(sql2Query, Query.JCR_SQL2);
            
            // Execute the query
            QueryResult result = query.execute();
            NodeIterator nodes = result.getNodes();

            // Loop through the results and return the kalturaVideoId in JSON format
            while (nodes.hasNext()) {
                Node node = nodes.nextNode();
                if (node.hasProperty("kalturaVideoId")) {
                    String kalturaVideoId = node.getProperty("kalturaVideoId").getString();

                    // Create the JSON response with the kalturaVideoId
                    JSONObject jsonResponse = new JSONObject();
                    jsonResponse.put("id", kalturaVideoId);

                    // Set response content type and return the JSON
                    response.setContentType("application/json");
                    response.setStatus(SlingHttpServletResponse.SC_OK);
                    response.getWriter().write(jsonResponse.toString());

                    // Only return the first matching result for demonstration
                    return;
                }
            }

            // If no results found, return a 404 or appropriate response
            response.setStatus(SlingHttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"message\": \"No kalturaVideoId found\"}");

        } catch (RepositoryException e) {
            LOG.error("Error executing JCR query", e);
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Error executing JCR query: " + e.getMessage());
        } catch (JSONException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
}

