package com.adobe.aem.CapStone.core.schedulers;

import org.apache.sling.commons.scheduler.ScheduleOptions;
import org.apache.sling.commons.scheduler.Scheduler;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



@Component(immediate = true,service =Runnable.class )
@Designate(ocd = SchedulerConfiguration.class)
public class ExampleScheduler implements Runnable {

     private static final Logger log=LoggerFactory.getLogger(ExampleScheduler.class);


    @Reference
    Scheduler scheduler;
    @Activate
    public  void activate(SchedulerConfiguration config){
        addScheduler(config);        
    }
    public void addScheduler(SchedulerConfiguration config){
        if(config.enabled_Scheduler()){
            ScheduleOptions scheduleOptions = scheduler.EXPR(config.expression());
            scheduleOptions.name(config.getService_Name());
            scheduleOptions.canRunConcurrently(config.concurrent());
            scheduler.schedule(this, scheduleOptions);
        }
    }
    @Deactivate
    public void deactivate(SchedulerConfiguration config){
        unscheduler(config);
    }

    public void unscheduler(SchedulerConfiguration config){
        scheduler.unschedule(config.getService_Name());

    }

    @Override
    public void run() {

    }

}
