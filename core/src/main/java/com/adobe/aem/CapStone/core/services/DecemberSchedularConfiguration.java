package com.adobe.aem.CapStone.core.services;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.AttributeType;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "December Schedular Configuration" , description = "Custom Schedualr Configuration")
public @interface DecemberSchedularConfiguration {


    @AttributeDefinition(
        name = "Schedular Name",
        type = AttributeType.STRING,
        description = "Enter the Name of the Service"
    )public String get_ServiceName() default "december Service";

    @AttributeDefinition(
        name = "can run concurrent",
        type = AttributeType.BOOLEAN,
        description = "Select if you want your schedular to run concurrent"
    )public boolean concurrent() default true;

    @AttributeDefinition(
        name = "Enable Schedular",
        type = AttributeType.BOOLEAN,
        description = "Select if you want your schedular to execute"
    )public boolean enable() default true;

    @AttributeDefinition(
        name = "Cron Expression",
        type = AttributeType.STRING,
        description = "Mention the Expression when You want to Execute"
    )public String cronExpression() default "0 0/2 * 1/1 * ? *";   

}
