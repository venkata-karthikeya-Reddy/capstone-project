package com.adobe.aem.CapStone.core.services;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.AttributeType;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "Student Information" , description = "Enter the required Feilds")
public @interface StudentDetails {

    @AttributeDefinition(
        name = "Student Name",
        type = AttributeType.STRING,
        description ="Enter Your Name"        
    )public String getStudentName() default "karthik";

}
