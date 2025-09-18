package com.adobe.aem.CapStone.core.listeners;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = EventHandler.class,
           immediate = true ,
           property = {
            EventConstants.EVENT_TOPIC+"=org/apache/sling/api/resource/Resource/ADDED",
            EventConstants.EVENT_TOPIC+"=org/apache/sling/api/resource/Resource/REMOVED",
            EventConstants.EVENT_TOPIC+"=org/apache/sling/api/resource/Resource/CHANGED",
            // EventConstants.EVENT_TOPIC+"=com/day/cq/replication",
            EventConstants.EVENT_FILTER+"=(|(|(path=/content/CapStone/us/en/*)(path=/content/CapStone/us/en/eu/*))(type=activate))"
           })
public class EventHandlerPratice implements EventHandler{

    public static final Logger log=LoggerFactory.getLogger(EventHandlerPratice.class);

    @Override
    public void handleEvent(Event event) {
        log.info("Event Handler is Executed...");
        log.info("Topic Name{}",event.getTopic());

        String[] propertyName = event.getPropertyNames();
        for (String name : propertyName) {
            log.info("property Name{} , property Value{}", name,event.getProperty(name).toString());            
        }       
    }

}
