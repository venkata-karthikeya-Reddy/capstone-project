package com.adobe.aem.CapStone.core.servlets;

import com.adobe.granite.ui.components.ds.DataSource;
import com.adobe.granite.ui.components.ds.SimpleDataSource;
import com.adobe.granite.ui.components.ds.ValueMapResource;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceMetadata;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.wrappers.ValueMapDecorator;
import javax.servlet.Servlet;
import javax.servlet.ServletException;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

@Component(
    service = Servlet.class,
    property = {
        "sling.servlet.resourceTypes=capstone/components/datasource/publicusers",
        "sling.servlet.methods=GET"
    }
)
public class PublicUserDropdownServlet extends SlingAllMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException {

        try {
            // Fetch users from API
            String apiUrl = "https://jsonplaceholder.typicode.com/users";
            URL url = new URL(apiUrl);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                json.append(line);
            }
            in.close();
            con.disconnect();

            JSONArray users = new JSONArray(json.toString());
            List<Resource> dropdownList = new ArrayList<>();
            ResourceResolver resolver = request.getResourceResolver();

            for (int i = 0; i < users.length(); i++) {
                JSONObject user = users.getJSONObject(i);
                ValueMap vm = new ValueMapDecorator(new HashMap<>());
                vm.put("value", user.getInt("id"));
                vm.put("text", user.getString("name"));

                Resource res = new ValueMapResource(resolver, new ResourceMetadata(), "nt:unstructured", vm);
                dropdownList.add(res);
            }

            DataSource ds = new SimpleDataSource(dropdownList.iterator());
            request.setAttribute(DataSource.class.getName(), ds);

        } catch (Exception e) {
            throw new ServletException("Failed to get dropdown data", e);
        }
    }
}
