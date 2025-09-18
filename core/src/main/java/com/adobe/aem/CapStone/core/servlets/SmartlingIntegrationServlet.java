package com.adobe.aem.CapStone.core.servlets;

import com.adobe.aem.CapStone.core.services.SmartlingService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;
import java.util.List;

@Component(service = Servlet.class)
@SlingServletPaths(value = {
    "/bin/smartling/projects",
    "/bin/smartling/jobs"
})
public class SmartlingIntegrationServlet extends SlingAllMethodsServlet {
    
    private static final Logger logger = LoggerFactory.getLogger(SmartlingIntegrationServlet.class);
    
    @Reference
    private SmartlingService smartlingService;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            String path = request.getPathInfo();
            if (path == null) {
                logger.warn("Invalid request received with null path");
                sendErrorResponse(response, 400);
                return;
            }
            
            JSONArray result = new JSONArray();
            
            if (path.endsWith("/projects")) {
                processProjectsRequest(response, result);
            } 
            else if (path.endsWith("/jobs")) {
                processJobsRequest(request, response, result);
            } else {
                logger.warn("Invalid endpoint accessed: {}", path);
                sendErrorResponse(response, 404);
                return;
            }
            
            if (result.length() > 0) {
                response.getWriter().write(result.toString());
                logger.debug("Successfully returned {} items", result.length());
            } else {
                logger.debug("Returning empty result set");
                response.getWriter().write(result.toString());
            }
            
        } catch (JSONException e) {
            logger.error("JSON processing error", e);
            sendErrorResponse(response, 500);
        }
    }

    private void processProjectsRequest(SlingHttpServletResponse response, JSONArray result) 
            throws JSONException, IOException {
        try {
            List<JSONObject> projects = smartlingService.getProjects();
            logger.debug("Retrieved {} projects from service", projects.size());
            
            for (JSONObject project : projects) {
                try {
                    result.put(createDropdownItem(
                        project.getString("projectId"),
                        project.getString("projectName")
                    ));
                } catch (JSONException e) {
                    logger.warn("Skipping invalid project entry", e);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to retrieve projects from Smartling service", e);
            sendErrorResponse(response, 500);
        }
    }

    private void processJobsRequest(SlingHttpServletRequest request, 
                                  SlingHttpServletResponse response, 
                                  JSONArray result) 
            throws JSONException, IOException {
        String projectId = request.getParameter("projectId");
        if (projectId == null || projectId.isEmpty()) {
            logger.warn("Jobs request received without projectId parameter");
            sendErrorResponse(response, 400);
            return;
        }
        
        try {
            List<JSONObject> jobs = smartlingService.getJobs(projectId);
            logger.debug("Retrieved {} jobs for project {}", jobs.size(), projectId);
            
            for (JSONObject job : jobs) {
                try {
                    result.put(createDropdownItem(
                        job.getString("translationJobUid"),
                        job.getString("jobName")
                    ));
                } catch (JSONException e) {
                    logger.warn("Skipping invalid job entry for project {}", projectId, e);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to retrieve jobs for project {}", projectId, e);
            sendErrorResponse(response, 500);
        }
    }

    private JSONObject createDropdownItem(String value, String text) throws JSONException {
        return new JSONObject()
            .put("value", value)
            .put("text", text);
    }

    private void sendErrorResponse(SlingHttpServletResponse response, int status) 
            throws IOException {
        response.setStatus(status);
        try {
            String errorMessage = getDefaultErrorMessage(status);
            JSONObject error = new JSONObject()
                .put("status", "error")
                .put("message", errorMessage);
            response.getWriter().write(error.toString());
            logger.debug("Sent error response with status {}", status);
        } catch (JSONException e) {
            logger.error("Failed to format error response", e);
            response.setStatus(500);
            response.getWriter().write("{\"status\":\"error\"}");
        }
    }

    private String getDefaultErrorMessage(int status) {
        switch (status) {
            case 400: return "Bad request";
            case 404: return "Resource not found";
            case 500: return "Internal server error";
            default: return "An error occurred";
        }
    }
}