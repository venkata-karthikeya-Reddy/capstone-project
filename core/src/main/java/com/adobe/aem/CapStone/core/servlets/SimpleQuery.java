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
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;

@Component(service = Servlet.class,immediate = true)
@SlingServletPaths(value = "/bin/query/immediate")
public class SimpleQuery extends SlingAllMethodsServlet{

    @Reference
    QueryBuilder queryBuilder;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {

               

                Map<String,String> predicate=new HashMap<>();
                predicate.put("type", "cq:page");
                predicate.put("path", "/content/we-retail/us/en");
                predicate.put("p.limit", "10");
                
                Query query = queryBuilder.createQuery(PredicateGroup.create(predicate),request.getResourceResolver().adaptTo(Session.class));
                SearchResult result = query.getResult();
                List<Hit> hits = result.getHits();
                JsonArrayBuilder jab = Json.createArrayBuilder();
                for (Hit hit : hits) {
                    
                    try {
                        JsonObjectBuilder job = Json.createObjectBuilder();
                        Resource resource = hit.getResource();
                        Resource content = resource.getResourceResolver().getResource(resource.getPath()+"/jcr:content");
                        job.add("jcr:title",content.getValueMap().get("jcr:title", String.class));
                        job.add("Path", resource.getPath());
                        jab.add(job);
                    } catch (RepositoryException e) {
                        e.printStackTrace();                        
                    }                    
                }
                response.getWriter().write(jab.build().toString());
    }


}

