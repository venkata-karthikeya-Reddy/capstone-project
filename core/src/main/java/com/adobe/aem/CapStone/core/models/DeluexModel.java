package com.adobe.aem.CapStone.core.models;

import javax.inject.Inject;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;

@Model(adaptables = Resource.class,defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class DeluexModel {

    @Inject
    public String text;

    @Inject
    private String chevronStyle;

    public String getText() {
        return text;
    }

    public String getChevronStyle() {
        if(chevronStyle == null && chevronStyle.isEmpty()){
            return "double-black";
        }
        return chevronStyle;
    }
}
