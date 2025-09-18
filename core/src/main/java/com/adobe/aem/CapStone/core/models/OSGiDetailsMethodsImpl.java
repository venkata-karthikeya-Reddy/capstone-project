package com.adobe.aem.CapStone.core.models;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;

import com.adobe.aem.CapStone.core.services.OSGiDetailsMethods;

@Model(adaptables = {Resource.class,SlingHttpServletRequest.class},defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class OSGiDetailsMethodsImpl {

    @OSGiService
    OSGiDetailsMethods config;
    
    public String getStudentName(){
        return config.getStudentName();
    }
}
