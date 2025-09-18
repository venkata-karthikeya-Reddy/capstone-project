package com.adobe.aem.CapStone.core.services;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.AttributeType;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.osgi.service.metatype.annotations.Option;

@ObjectClassDefinition(name = "Student Details" , description = "Enter You details")
public @interface StudentInformation {

    @AttributeDefinition(
        name = "Student Name",
        type = AttributeType.STRING,
        description = "Enter your Name"
    )public String getStudentName() default "kabckja";

    @AttributeDefinition(
        name = "Roll number",
        type = AttributeType.INTEGER,
        description = "Enter your RollNumber"
    )public int getRollNUmber() default 3; 

    @AttributeDefinition(
        name = "Regular",
        type = AttributeType.BOOLEAN,
        description = "Select if your are Regular"
    )public boolean getRegular() default true;

    @AttributeDefinition(
        name = "Subjects",
        type = AttributeType.STRING,
        description = "See your subjects"
    )public String[] getSubjects() default {"math","English","Computers"};

    @AttributeDefinition(
        name = "countries",
        type = AttributeType.STRING,
        description = "select your countries",
        options = {
            @Option(label = "India" ,value = "india"),
            @Option(label = "USA" , value = "usa")
        }
    )public String getCountries() default "India";

}
