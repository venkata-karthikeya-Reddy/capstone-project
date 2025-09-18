package com.adobe.aem.CapStone.core.servlets;


import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.CapStone.core.services.AlgoliaSearchConfigService;
import com.adobe.aem.CapStone.core.services.ColorWallConfigservice;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;

@Component(service = Servlet.class,
        immediate = true,
        property = {
                "sling.servlet.methods=GET",
                "sling.servlet.paths=/bin/algolia/search"
        })
public class AlgoliaSearchServlet extends SlingAllMethodsServlet {

    private static final Logger LOG = LoggerFactory.getLogger(AlgoliaSearchServlet.class);

    @Reference
    private AlgoliaSearchConfigService algoservice;
    @Reference
    private ColorWallConfigservice  colorWallConfigservice;
 

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {

             String[] facets =colorWallConfigservice.getFacets() ;
             String indexName = colorWallConfigservice.getIndexName();

        String searchQuery = request.getParameter("query");
        LOG.info("Received search query: {}", searchQuery);

        String jsonResponse = algoservice.performSearch(searchQuery, facets, indexName);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(jsonResponse);
    }
}