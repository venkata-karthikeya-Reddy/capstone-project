package com.adobe.aem.CapStone.core.services;

import java.util.HashMap;
import java.util.Map;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Reference;

public class CapstoneServiceUser {

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    public ResourceResolver getResourceResolver(){ 
        Map<String, Object> serviceUser = new HashMap<>(); 
         serviceUser.put(ResourceResolverFactory.SUBSERVICE, "karthik");
        ResourceResolver serviceResourceResolver=null;
        try {
           serviceResourceResolver = resourceResolverFactory.getServiceResourceResolver(serviceUser);
        } catch (LoginException e) {
            e.printStackTrace();
        }
        return serviceResourceResolver;
    }  

}
