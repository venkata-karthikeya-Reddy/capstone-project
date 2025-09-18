package com.adobe.aem.CapStone.core.servlets;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.osgi.framework.Constants;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;

@Component(service = Servlet.class,
           property = {
               Constants.SERVICE_DESCRIPTION + "=Page Details Servlet",
               "sling.servlet.methods=GET",
               "sling.servlet.paths=/bin/page-details"
           })
public class PageDetailsServlet extends SlingAllMethodsServlet {

    private static final Logger log=LoggerFactory.getLogger(PageDetailsServlet.class);

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {
        String pagePath = request.getParameter("path");

        response.setContentType("application/json");
        JSONObject json = new JSONObject();
        try{
            if (pagePath != null && !pagePath.isEmpty()) {
                ResourceResolver resolver = request.getResourceResolver();
                PageManager pageManager = resolver.adaptTo(PageManager.class);
                if (pageManager != null) {
                    Page page = pageManager.getPage(pagePath);
                    if (page != null) {
                        json.put("title", page.getTitle());
                        json.put("name", page.getName());
                        json.put("path", page.getPath());
                        json.put("lastModified", page.getLastModified() != null ? page.getLastModified().getTime() : "N/A");
                    } else {
                        json.put("error", "Page not found.");
                    }
                }
            } else {
                json.put("error", "Path parameter is missing.");
            }

        }catch(Exception E){
            // log.info("Log Message"+E.printStackTrace());
        }

        

        response.getWriter().write(json.toString());
    }
}
