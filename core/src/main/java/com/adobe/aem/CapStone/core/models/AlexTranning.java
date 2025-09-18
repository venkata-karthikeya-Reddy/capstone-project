package com.adobe.aem.CapStone.core.models;

import javax.inject.Inject;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.Required;
import org.apache.sling.models.annotations.injectorspecific.InjectionStrategy;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(adaptables = Resource.class,defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class AlexTranning {

    public static final int MAX_LENGTH = 10;

    private static final String status = "active";

    @ValueMapValue(injectionStrategy=InjectionStrategy.OPTIONAL)
    private String text;
  
    @ValueMapValue(injectionStrategy = InjectionStrategy.REQUIRED)
    @Optional
    private String firsttext;

    @Inject
    @Required
    private String multiDatePicker;


    public String getText(){
        return text;
    }

    public static int getMaxLength() {
        return MAX_LENGTH;
    }

    public String getMultiDatePicker() {
        return multiDatePicker;
    }

    public String getFirsttext() {
        return firsttext;
    }

    public static String getStatus() {
        return status;
    }

}
