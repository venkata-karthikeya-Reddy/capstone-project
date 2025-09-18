package com.adobe.aem.CapStone.core.servlets;

import java.io.IOException;

import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.apache.commons.lang.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.model.WorkflowModel;

@Component(service = Servlet.class,immediate = true)
@SlingServletResourceTypes(resourceTypes = {"CapStone/components/page","foundation/components/parsys"},
                                            selectors={"add","sub","surge"},
                                            extensions = {"txt","json"})
@SlingServletPaths(value = "/bin/recent/workflow")
public class SimpleWorkflow extends SlingAllMethodsServlet{

  private static final Logger log=LoggerFactory.getLogger(SimpleWorkflow.class);
  private String work;

  @Override
  protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
          throws ServletException, IOException {
            ResourceResolver resourceResolver = request.getResourceResolver();
            String payload = request.getParameter("page");
            try{
            if(StringUtils.isNotBlank(payload)){
              WorkflowSession ws = resourceResolver.adaptTo(WorkflowSession.class);
              WorkflowModel wm = ws.getModel("/var/workflow/models/pagecreation");
              WorkflowData wd = ws.newWorkflowData("JCR_PATH", payload);
              work=ws.startWorkflow(wm, wd).getState();
              
            }
          }catch(Exception E){
            log.info("Showing Workflow Exception or error{}",E.getMessage());
          }
         log.info("This work flow has executed successfull....", payload);         
      response.getWriter().write(work);   
         
  }


 

}
