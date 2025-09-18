package com.adobe.aem.CapStone.core.listeners;

import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.adobe.aem.CapStone.core.services.CapstoneServiceUser;
import com.day.cq.replication.ReplicationAction;

@Component(
    service = EventHandler.class,
    immediate = true,
    property = {
        EventConstants.EVENT_TOPIC + "=" + ReplicationAction.EVENT_TOPIC,
        EventConstants.EVENT_FILTER + "=(&(type=ACTIVATE)(paths=/content/CapStone/us/*))"
    }
)
public class PageActivationEventHandler implements EventHandler {

    private static final Logger log = LoggerFactory.getLogger(PageActivationEventHandler.class);

    @Reference
    private CapstoneServiceUser capstoneServiceUser;

    @Override
    public void handleEvent(Event event) {
        log.info("Inside the Handle Event Method...");

        String[] paths = (String[]) event.getProperty("paths");
        if (paths == null || paths.length == 0) {
            log.info("No paths found in the event.");
            return;
        }

        ResourceResolver resourceResolver = capstoneServiceUser.getResourceResolver();

        if (resourceResolver == null) {
            log.error("Failed to obtain service ResourceResolver.");
            return;
        }

        try {
            for (String path : paths) {
                String contentPath = path + "/jcr:content";
                Resource contentResource = resourceResolver.getResource(contentPath);

                if (contentResource != null) {
                    log.info("Got the content resource: {}", contentPath);
                    ModifiableValueMap map = contentResource.adaptTo(ModifiableValueMap.class);

                    if (map != null) {
                        map.put("published", true);
                        resourceResolver.commit();
                        log.info("Set 'published=true' on {}", contentPath);
                    } else {
                        log.warn("Could not adapt resource to ModifiableValueMap: {}", contentPath);
                    }
                } else {
                    log.warn("Resource not found at path: {}", contentPath);
                }
            }
        } catch (PersistenceException e) {
            log.error("PersistenceException while committing changes: ", e);
        } finally {
            if (resourceResolver.isLive()) {
                resourceResolver.close();
                log.info("ResourceResolver closed.");
            }
        }
    }
}
