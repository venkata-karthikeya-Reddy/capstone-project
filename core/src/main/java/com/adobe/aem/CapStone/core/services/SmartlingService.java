package com.adobe.aem.CapStone.core.services;

import java.util.List;
import org.json.JSONObject;

public interface SmartlingService {
    String getAuthToken() throws Exception;
    List<JSONObject> getProjects() throws Exception; 
    List<JSONObject> getJobs(String projectId) throws Exception;
}