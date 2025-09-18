package com.adobe.aem.CapStone.core.servlets;

import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.propertytypes.ServiceDescription;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.servlet.Servlet;
import java.io.IOException;

@Component(
    service = {Servlet.class},
    property = {
        "sling.servlet.resourceTypes=CapStone/components/component",
        "sling.servlet.methods=GET"
    }
)
@ServiceDescription("Servlet to fetch DAM metadata in JSON format")
public class Dam extends SlingAllMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String nodePath = request.getParameter("nodePath"); // Get node path from query parameter
        if (nodePath == null || nodePath.isEmpty()) {
            response.getWriter().write("{\"error\": \"Node path parameter is missing\"}");
            return;
        }

        try {
            // Get the JCR node from the path
            Resource nodeResource = request.getResourceResolver().getResource(nodePath);
            if (nodeResource == null) {
                response.getWriter().write("{\"error\": \"The given path is not valid.\"}");
                return;
            }

            JsonObject jsonResponse = new JsonObject();
            JsonObject metadataJson = fetchMetadataForNode(nodeResource);
            jsonResponse.add("metadata", metadataJson);

            response.getWriter().write(jsonResponse.toString());
        } catch (Exception e) {
            response.getWriter().write("{\"error\": \"Error processing the request: " + e.getMessage() + "\"}");
        }
    }

    private JsonObject fetchMetadataForNode(Resource nodeResource) throws RepositoryException {
        JsonObject metadataJson = new JsonObject();
        Session session = nodeResource.getResourceResolver().adaptTo(Session.class);

        if (session != null) {
            Node jcrNode = nodeResource.adaptTo(Node.class);
            if (jcrNode != null) {
                // Retrieve the metadata node from 'jcr:content/metadata' if it exists
                try {
                    Node metadataNode = jcrNode.hasNode("jcr:content/metadata") ? jcrNode.getNode("jcr:content/metadata") : null;
                    if (metadataNode != null) {
                        // Retrieve only the jcr:title property from the metadata node
                        if (metadataNode.hasProperty("jcr:title")) {
                            String title = metadataNode.getProperty("jcr:title").getString();
                            metadataJson.addProperty("jcr:title", title);
                        } else {
                            metadataJson.addProperty("error", "jcr:title not found.");
                        }
                    } else {
                        metadataJson.addProperty("error", "No metadata node found.");
                    }
                } catch (RepositoryException e) {
                    metadataJson.addProperty("error", "Error fetching metadata: " + e.getMessage());
                }
            } else {
                metadataJson.addProperty("error", "Invalid node path.");
            }
        } else {
            metadataJson.addProperty("error", "Unable to get JCR session.");
        }

        return metadataJson;
    }
}
