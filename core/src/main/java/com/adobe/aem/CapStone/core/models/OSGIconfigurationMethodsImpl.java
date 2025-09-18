package com.adobe.aem.CapStone.core.models;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;

import com.adobe.aem.CapStone.core.services.OSGIconfigurationMethods;

@Model(adaptables = {SlingHttpServletRequest.class,Resource.class},defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class OSGIconfigurationMethodsImpl {

    @OSGiService
    OSGIconfigurationMethods config;

    public String getStudentName(){
        return config.getStudentName();
    }
    public int getRollNUmber(){
        return config.getRollNUmber();
    }
    public boolean getRegular(){
        return config.getRegular();
    }
    public String[] getSubjects(){
        return config.getSubjects();
    }
    public String getCountries(){
        return config.getCountries();
    }

}
