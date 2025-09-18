package com.adobe.aem.CapStone.core.servlets;

import java.io.IOException;

import javax.json.Json;
import javax.json.JsonObjectBuilder;
import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;

import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;

@Component(service = Servlet.class)
// property = {"sling.servlet.paths=/bin/recent/dec"})

// @SlingServletPaths(value = "/karthik/recent/dec")
@SlingServletResourceTypes(
    resourceTypes = {"CapStone/components/component","CapStone/components/AlexTranning"},
    selectors = {"add","sub","surge"},
    extensions = {"txt","json"}
)
public class DecServlet extends SlingAllMethodsServlet{

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {
                JsonObjectBuilder job = Json.createObjectBuilder();
                job.add("data", "Calling servlets Using Path based Servlet");
                job.add("Website", "www.surgesoftwaresolutions.com");
                response.getWriter().write(job.build().toString());        
    }

}
