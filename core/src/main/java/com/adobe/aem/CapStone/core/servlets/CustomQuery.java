package com.adobe.aem.CapStone.core.servlets;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.json.Json;
import javax.json.JsonArrayBuilder;
import javax.json.JsonObjectBuilder;
import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;

@Component(service = Servlet.class,
    property = {
        "sling.servlet.resourceTypes=CapStone/components/component",
        "sling.servlet.methods=GET"
    })
public class CustomQuery extends SlingAllMethodsServlet {

    private static final Logger log=LoggerFactory.getLogger(CustomQuery.class);

    @Reference
    QueryBuilder queryBuilder;

   @Override
   protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
           throws ServletException, IOException {

            Map<String,String> predicate=new HashMap<>();
            predicate.put("type", "cq:Page");
            predicate.put("path", "/content/we-retail/us/en");
            predicate.put("orderby", "jcr:content/cq:created");
            predicate.put("orderby.sort", "desc");
            predicate.put("p.limit", "10");

            Query query = queryBuilder.createQuery(PredicateGroup.create(predicate), request.getResourceResolver().adaptTo(Session.class)); 
            SearchResult result = query.getResult();
            List<Hit> hits = result.getHits(); 
            JsonArrayBuilder jab = Json.createArrayBuilder();    
            
            for (Hit hit : hits) {
                
                try {
                    JsonObjectBuilder job = Json.createObjectBuilder();
                    Resource resource = hit.getResource();
                    if (resource !=null) {
                        Resource content = resource.getResourceResolver().getResource(resource.getPath()+"/jcr:content"); 
                        if(content !=null){
                            String title = content.getValueMap().get("jcr:title", String.class);
                            String createdBy = content.getValueMap().get("jcr:createdBy",String.class);
                            String slingresource = content.getValueMap().get("sling:resourceType",String.class);
                            if (title !=null || createdBy !=null || slingresource !=null) {                            
                                job.add("jcr:title", title);
                                job.add("jcr:createdBy", createdBy);
                                job.add("sling:resourceType", slingresource);
                            }else{
                                job.add("JCr:title", "No Title");
                            }

                        }  else{
                            job.add("content","null");
                        } 

                    }else{
                        job.add("resource", resource.getPath());
                    }
                    job.add("Path", resource.getPath());
                    jab.add(job);
                } catch (RepositoryException e) {
                  log.info("There is an Exception While Accessing the Respository " + e);
                }

                                
            }

            response.getWriter().write(jab.build().toString());                   
   }
    

}
