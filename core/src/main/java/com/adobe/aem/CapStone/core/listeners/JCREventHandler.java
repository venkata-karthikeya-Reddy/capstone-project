package com.adobe.aem.CapStone.core.listeners;


import javax.jcr.LoginException;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.observation.Event;
import javax.jcr.observation.EventIterator;
import javax.jcr.observation.EventListener;

import org.apache.sling.jcr.api.SlingRepository;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Component(service = EventListener.class,immediate = true)
public class JCREventHandler implements EventListener {

    private static final Logger log=LoggerFactory.getLogger(JCREventHandler.class);
    private Session session;

    @Reference
    SlingRepository slingRepository;

    @Activate
    public void activate(){
        try {
            session = slingRepository.loginService("karthik", null);
            session.getWorkspace().getObservationManager().addEventListener(
                this, 
                Event.NODE_ADDED | Event.PROPERTY_ADDED,
                "/content/CapStone/us/en", 
                true, 
                null, 
                null, 
                true);

        }  catch (RepositoryException e) {
           log.info("Error while adding Event Listener : {}",e.getLocalizedMessage());
            e.printStackTrace();
        }

    }


    @Override
    public void onEvent(EventIterator eventIterator) {
        while (eventIterator.hasNext()) {
            try {
                log.info("\n path :{}",eventIterator.nextEvent().getPath());
            } catch (RepositoryException e) {
                
                e.printStackTrace();
            }
            
        }
        
    }

  

}
