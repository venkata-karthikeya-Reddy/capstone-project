package com.adobe.aem.CapStone.core.servlets;


import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.AttributeType;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "Example Scheduler Configuration",description = "Example Scheduler")
public @interface SchedulerConfigurationPratice {

    @AttributeDefinition(
        name = "Service Name",
        type = AttributeType.STRING,
        description = "Enter the service Name"
    )public String getService_Name() default "Partice";

    @AttributeDefinition(
        name = "Can Run Concurrent",
        type = AttributeType.BOOLEAN,
        description = "can run concurrent"
    )public boolean concurrent() default false;

    @AttributeDefinition(
        name = "Enable Scheduler",
        type = AttributeType.BOOLEAN,
        description = "Enable Scheduler"
    )public boolean enabled_Scheduler() default true;

    @AttributeDefinition(
        name = "Enter Expression",
        type = AttributeType.STRING,
        description = "Enter the corn Expression"
    )public String get_expression() default "0 0/1 * 1/1 * ? *";   

}

