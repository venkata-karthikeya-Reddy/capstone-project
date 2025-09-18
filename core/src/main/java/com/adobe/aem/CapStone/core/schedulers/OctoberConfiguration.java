package com.adobe.aem.CapStone.core.schedulers;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.AttributeType;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "October Scheduler",description = "October Scheduler Partice")
public @interface OctoberConfiguration {

    @AttributeDefinition(
        name = "service Name",
        type = AttributeType.STRING,
        description = "Enter your scheduler Name"
        )public String getService_Name() default "Partice";

    @AttributeDefinition(
            name = "can run concurrect",
            type = AttributeType.BOOLEAN,
            description = "Can run concurrent or not"
        )public boolean concurrent() default false;

    @AttributeDefinition(
            name = "Enable Scheduler",
            type = AttributeType.BOOLEAN,
            description = "Enable the scheduler"
        )public boolean enabled_scheduler() default true;    
     
     @AttributeDefinition(
            name = "Enter tye Expression",
            type = AttributeType.STRING,
            description = "Enter the Expression"
        )public String experssion() default "0 0/1 * 1/1 * ? *";    


}
