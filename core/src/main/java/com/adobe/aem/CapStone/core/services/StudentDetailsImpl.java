package com.adobe.aem.CapStone.core.services;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.metatype.annotations.Designate;

@Component(service =OSGiDetailsMethods.class)
@Designate(ocd = StudentDetails.class)
public class StudentDetailsImpl implements OSGiDetailsMethods{

    private String studentName;

    @Activate
    protected void start(StudentDetails config){
       this.studentName= config.getStudentName();
    }

    @Override
    public String getStudentName() {
        return studentName;
    }  


}
