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
import org.osgi.service.component.annotations.Component;

import com.day.cq.wcm.api.Page;

@Component(service = {Servlet.class},
property = {"sling.servlet.paths=/bin/recent/article"})

// @SlingServletPaths(value = "/bin/recent/article")
// @SlingServletResourceTypes(
//     resourceTypes = {"CapStone/components/component"},
//     selectors = {"add","sub","surge"},
//     extensions = {"txt","json","xml"}
// )

public class ServletExample extends SlingAllMethodsServlet{

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {

                String query= "SELECT * FROM [cq:Page] AS s WHERE ISDESCENDANTNODE([/content/we-retail])\r\n" + //
                                        "AND (s.[jcr:content/cq:template] ='/conf/we-retail/settings/wcm/templates/hero-page'\r\n" + //
                                        "OR s.[jcr:content/sling:resourceType]='weretail/components/structure/page')\r\n" + //
                                        "order by s.[jcr:content/cq:created] desc ";   

                                        JsonArrayBuilder jab = Json.createArrayBuilder();

                    try{
                        ResourceResolver resourceResolver = request.getResourceResolver();
                       
                        Iterator<Resource> results = resourceResolver.findResources(query, Query.JCR_SQL2);
                        while (results.hasNext()) {
                            Resource resource =(Resource) results.next();   
                            Page page = resource.adaptTo(Page.class);     
                            JsonObjectBuilder json = Json.createObjectBuilder(); 
                            json.add("title", page.getTitle());
                            json.add("path", page.getPath());
                            json.add("cq:lastModifiedBy", page.getLastModifiedBy());
                            jab.add(json);                                                                      
                        }
                    }catch(Exception E){

                    }

                    response.getWriter().write(jab.build().toString());                       
                                        
            }
                
       
    }


