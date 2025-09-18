package com.adobe.aem.CapStone.core.servlets;

import java.io.IOException;

import javax.json.Json;
import javax.json.JsonObjectBuilder;
import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;

 @Component(service = Servlet.class 
//            property = {"sling.servlet.resourceTypes=CapStone/components/AlexTranning",
//                        "sling.servlet.methods=GET",
//                        "sling.servelt.selectors=data",
//                        "sling.servlet.extensions=json"}
        )
@SlingServletResourceTypes( resourceTypes = {"CapStone/components/AlexTranning","CapStone/components/teaser"},
                            selectors = {"add","sub","Surge"},
                            extensions = {"txt","json"})
// @SlingServletPaths(value ="/karthik/custom/us")
public class CustomUsServlet extends SlingAllMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {
                JsonObjectBuilder job = Json.createObjectBuilder();
                job.add("data", "data calling From Path Based Servlet");
                job.add("Surge Softeware Solutions", "US AEM Tranning");
                job.add("website", "www.surge.co.in");

                response.getWriter().write(job.build().toString());        
    }

}
