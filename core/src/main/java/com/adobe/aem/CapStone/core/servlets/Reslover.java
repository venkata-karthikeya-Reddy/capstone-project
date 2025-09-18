package com.adobe.aem.CapStone.core.servlets;

import java.io.IOException;

import javax.json.Json;
import javax.json.JsonArrayBuilder;
import javax.json.JsonObjectBuilder;
import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;

@Component(service = Servlet.class, immediate = true)
@SlingServletPaths(value = "/bin/recent/resource")
public class Reslover extends SlingAllMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");  // Ensure the response is returned as JSON
        ResourceResolver resourceResolver = request.getResourceResolver();
        
        // Get the resource from the specified path
        Resource resource = resourceResolver.getResource("/content/CapStone/us/en");

        // Initialize a JSON Array Builder to build the response
        JsonArrayBuilder jab = Json.createArrayBuilder();
        
        if (resource != null) {
            // Get child resource jcr:content
            Resource child = resource.getChild("jcr:content");

            // Build the JSON object to hold the page title and path
            JsonObjectBuilder job = Json.createObjectBuilder();
            if (child != null) {
                ValueMap valueMap = child.getValueMap();
                
                // Get the page title and path
                String pageTitle = valueMap.get("jcr:title", String.class);
                if (pageTitle != null) {
                    job.add("Jcr:title", pageTitle);  // Add title to JSON object
                } else {
                    job.add("Jcr:title", "Title not available");
                }

                String path = resource.getPath();
                job.add("page Path", path);  // Add page path to JSON object
            } else {
                job.add("error", "jcr:content resource not found");
            }

            // Add the JSON object to the array
            jab.add(job);
        } else {
            jab.add(Json.createObjectBuilder().add("error", "Resource not found at /content/CapStone/us/en"));
        }

        // Write the final JSON response
        response.getWriter().write(jab.build().toString());
    }
}
