package com.adobe.aem.CapStone.core.servlets;

import com.day.cq.commons.jcr.JcrConstants;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.framework.Constants;

import javax.jcr.RepositoryException;
import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;

import static org.apache.sling.api.servlets.ServletResolverConstants.SLING_SERVLET_PATHS;

@Component(service = Servlet.class)
@SlingServletPaths(value = "/bin/addCustomProperty")
public class AddCustomPropertyServlet extends SlingAllMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {

        String pagePath = request.getParameter("page");

        if (pagePath == null || pagePath.isEmpty()) {
            response.setStatus(SlingHttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Missing 'page' parameter.");
            return;
        }

        ResourceResolver resolver = request.getResourceResolver();
        String contentPath = pagePath + "/" + JcrConstants.JCR_CONTENT;

        Resource contentResource = resolver.getResource(contentPath);

        if (contentResource == null) {
            response.setStatus(SlingHttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("jcr:content not found for the given page.");
            return;
        }

        try {
            ModifiableValueMap properties = contentResource.adaptTo(ModifiableValueMap.class);
            if (properties != null) {
                properties.put("custom", true);
                resolver.commit(); // Save the changes
                response.setStatus(SlingHttpServletResponse.SC_OK);
                response.getWriter().write("Property 'custom: true' added successfully.");
            } else {
                response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("Failed to adapt to ModifiableValueMap.");
            }
        } catch (Exception e) {
            response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Error while setting property: " + e.getMessage());
        }
    }
}
