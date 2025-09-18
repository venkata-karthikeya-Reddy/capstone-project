package com.adobe.aem.CapStone.core.servlets;

import java.io.IOException;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletResponse;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Component;


@Component(service = Servlet.class)
@SlingServletPaths(value = "/bin/karthik/service")  
public class PathServlet extends SlingAllMethodsServlet{

   

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {
                // Get the page parameter from the request
        String path = request.getParameter("page");

        // If the parameter is missing or empty, return a bad request response
        if (path == null || path.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Missing 'page' parameter.");
            return;
        }

        // Get the resource resolver to fetch resources
        ResourceResolver resourceResolver = request.getResourceResolver();
       Resource resource = resourceResolver.getResource(path);

        // If the resource is not found, return a not found response
        if (resource == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("Page not found: " + path);
            return;
        }

        // Create a JSON array to hold the child pages
        JSONArray childPages = new JSONArray();

        // Loop through all child resources of the given page
        try{
        for (Resource child : resource.getChildren()) {
            // Only consider the child resources that are pages
            if (child.isResourceType("cq:Page")) {
                JSONObject childPage = new JSONObject();
                childPage.put("title", child.getValueMap().get("jcr:title", "Untitled"));
                childPage.put("path", child.getPath());
                childPages.put(childPage);
            }
        }
       }catch(JSONException e){

       }

        // Set the response type to JSON
        response.setContentType("application/json");
        response.getWriter().write(childPages.toString());

        
    }

}
