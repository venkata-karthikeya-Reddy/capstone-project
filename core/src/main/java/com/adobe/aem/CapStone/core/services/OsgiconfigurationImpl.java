package com.adobe.aem.CapStone.core.services;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.metatype.annotations.Designate;

@Component(service = OSGIconfigurationMethods.class)
@Designate(ocd = StudentInformation.class)
public class OsgiconfigurationImpl implements OSGIconfigurationMethods{

    private String studentName;
    private int rollNumber;
    private boolean regular;
    private String[] subjects;
    private String countries;

    @Activate()
    protected void start(StudentInformation config){
        config.getStudentName();
        config.getRollNUmber(); 
        config.getRegular();
        this.subjects= config.getSubjects();
        this.countries=config.getCountries();

    }

    @Override
    public String getStudentName() {
        return studentName;
    }

    @Override
    public int getRollNUmber() {
       return rollNumber;
    }

    @Override
    public boolean getRegular() {
       return regular;
    }

    @Override
    public String[] getSubjects() {
        return subjects;
    }

    @Override
    public String getCountries() {
        return countries;
    }
}
