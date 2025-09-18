package com.adobe.aem.CapStone.core.models;

import java.util.Date;

import javax.annotation.PostConstruct;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(adaptables = {Resource.class,SlingHttpServletRequest.class},defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class ArticleDetails {

    @ValueMapValue
    private String text;

    @ValueMapValue
    private String firsttext;

    @ValueMapValue
    private Date datePicker;

    private boolean articleExpired=false;

    public String getText() {
        return text;
    }

    public String getFirsttext() {
        return firsttext;
    }

    public Date getDatePicker() {
        return datePicker;
    }

    public boolean isArticleExpired() {
        return articleExpired;
    }

    @PostConstruct
    public void init(){
        Date today = new Date();
        if (datePicker !=null && datePicker.compareTo(today)>0) {
            this.articleExpired=true;            
        }

    }
}
