package com.adobe.aem.CapStone.core.schedulers;

import java.util.HashMap;
import java.util.Map;

import javax.json.Json;
import javax.json.JsonArrayBuilder;
import javax.json.JsonObjectBuilder;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.commons.scheduler.ScheduleOptions;
import org.apache.sling.commons.scheduler.Scheduler;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.CapStone.core.services.DecemberSchedularConfiguration;

@Component(service = Runnable.class, immediate = true)
@Designate(ocd = DecemberSchedularConfiguration.class)
public class DecemberSchedular implements Runnable {

    private static final Logger Log = LoggerFactory.getLogger(DecemberSchedular.class);

    private static final String SERVICE_USER = "karthik"; // Must match your service mapping

    @Reference
    private Scheduler scheduler;

    @Reference
    private ResourceResolverFactory resolverFactory;

    private String pagePath = "/content/CapStone/us/en"; // Replace with actual path

    public void addSchedular(DecemberSchedularConfiguration config) {
        if (config.enable()) {
            Log.info("Custom Scheduler has been created");
            ScheduleOptions scheduleOptions = scheduler.EXPR("0 * * * * ?");
            scheduleOptions.name(config.get_ServiceName());
            scheduleOptions.canRunConcurrently(config.concurrent());
            scheduler.schedule(this, scheduleOptions);
        }
    }

    @Activate
    @Modified
    public void activate(DecemberSchedularConfiguration config) {
        Log.info("Bundle is Activated");
        addSchedular(config);
    }

    public void removeSchedular(DecemberSchedularConfiguration config) {
        Log.info("Scheduler has been removed");
        scheduler.unschedule(config.get_ServiceName());
    }

    @Deactivate
    public void deactivate(DecemberSchedularConfiguration config) {
        removeSchedular(config);
    }

    @Override
    public void run() {
        try (ResourceResolver resourceResolver = getServiceResourceResolver()) {
            if (resourceResolver != null && resourceResolver.isLive()) {
                Resource contentResource = resourceResolver.getResource(pagePath);
                if (contentResource != null) {
                    Log.info("Got the child node: {}", contentResource.getPath());
                    Resource content = contentResource.getChild("jcr:content");

                    if (content != null) {
                        ValueMap properties = content.getValueMap();
                        JsonObjectBuilder job = Json.createObjectBuilder();
                        JsonArrayBuilder jab = Json.createArrayBuilder();

                        String title = properties.get("jcr:title", String.class);
                        String description = properties.get("jcr:description", String.class);

                        if (title != null || description != null) {
                            job.add("jcr:title", title != null ? title : "");
                            job.add("jcr:description", description != null ? description : "");
                            jab.add(job);
                            Log.info("jcr:title and jcr:description have been added: {} | {}", title, description);
                        } else {
                            Log.info("Properties are null or do not exist");
                        }
                    }
                } else {
                    Log.warn("Resource at path {} not found", pagePath);
                }
            }
        } catch (Exception e) {
            Log.error("Error while running scheduler: {}", e.getMessage(), e);
        }
    }

    private ResourceResolver getServiceResourceResolver() {
        Map<String, Object> params = new HashMap<>();
        params.put(ResourceResolverFactory.SUBSERVICE, SERVICE_USER);
        try {
            return resolverFactory.getServiceResourceResolver(params);
        } catch (Exception e) {
            Log.error("Failed to get service ResourceResolver: {}", e.getMessage(), e);
        }
        return null;
    }
}
