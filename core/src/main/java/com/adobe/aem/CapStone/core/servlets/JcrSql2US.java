package com.adobe.aem.CapStone.core.servlets;

import java.io.IOException;
import java.util.Iterator;

import javax.jcr.query.Query;
import javax.json.Json;
import javax.json.JsonArrayBuilder;
import javax.json.JsonObjectBuilder;
import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;

import com.day.cq.wcm.api.Page;



@Component(service = Servlet.class,immediate = true)
@SlingServletPaths(value = "/bin/us/SQL2")
public class JcrSql2US extends SlingAllMethodsServlet{

   
        @Override
        protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
                throws ServletException, IOException {

                    String query= "SELECT * FROM [cq:Page] AS s WHERE ISDESCENDANTNODE([/content/we-retail/us/en])\r\n" + //
                    "AND (s.[jcr:content/cq:template] =\"/conf/we-retail/settings/wcm/templates/hero-page\"\r\n" + //
                    "OR s.[jcr:content/sling:resourceType]=\"weretail/components/structure/page\")\r\n" + //
                    "order by s.[jcr:content/jcr:created] asc ";

                    ResourceResolver resourceResolver = request.getResourceResolver();
                    JsonArrayBuilder jab = Json.createArrayBuilder();
                    Iterator<Resource> result = resourceResolver.findResources(query, Query.JCR_SQL2);
                    while (result.hasNext()) {
                        Resource resource = result.next();
                        Page page = resource.adaptTo(Page.class);
                        JsonObjectBuilder job = Json.createObjectBuilder();
                        job.add("title", page.getTitle());
                        job.add("path", page.getPath());
                        jab.add(job);                                                
                    }

                    response.getWriter().write(jab.build().toString());
            
        }              

}
