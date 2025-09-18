package com.adobe.aem.CapStone.core.servlets;

import com.adobe.aem.CapStone.core.services.SmartlingService;
import com.adobe.granite.ui.components.ds.DataSource;
import com.adobe.granite.ui.components.ds.SimpleDataSource;
import com.adobe.granite.ui.components.ds.ValueMapResource;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceMetadata;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.api.wrappers.ValueMapDecorator;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Component(
    service = Servlet.class,
    property = {
        "sling.servlet.resourceTypes=CapStone/components/datasource/smartlingprojects",
        "sling.servlet.methods=GET"
    }
)
public class SmartlingProjectsDataSourceServlet extends SlingSafeMethodsServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(SmartlingProjectsDataSourceServlet.class);
    
    @Reference
    private SmartlingService smartlingService;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            // Get projects from Smartling service
            List<JSONObject> projects = smartlingService.getProjects();
            LOGGER.debug("Retrieved {} projects for datasource", projects.size());
            
            // Create list to hold datasource resources
            List<Resource> dropdownOptions = new ArrayList<>();
            ResourceResolver resolver = request.getResourceResolver();
            
            for (JSONObject project : projects) {
                // Create ValueMap for each option
                ValueMap vm = new ValueMapDecorator(new HashMap<>());
                vm.put("value", project.getString("projectId"));
                vm.put("text", project.getString("projectName"));
                
                // Create resource for the option
                dropdownOptions.add(new ValueMapResource(
                    resolver, 
                    new ResourceMetadata(), 
                    "nt:unstructured", 
                    vm
                ));
            }
            
            // Create DataSource from the options
            DataSource dataSource = new SimpleDataSource(dropdownOptions.iterator());
            request.setAttribute(DataSource.class.getName(), dataSource);
            
        } catch (Exception e) {
            LOGGER.error("Failed to create Smartling projects datasource", e);
            throw new ServletException(e);
        }
    }
}