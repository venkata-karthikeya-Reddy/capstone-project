package com.adobe.aem.CapStone.core.schedulers;

import org.apache.sling.commons.scheduler.Job;
import org.apache.sling.commons.scheduler.JobContext;
import org.apache.sling.commons.scheduler.ScheduleOptions;
import org.apache.sling.commons.scheduler.Scheduler;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service =Job.class,immediate = true )
@Designate(ocd = OctoberConfiguration.class)
public class OctoberScheduler implements Job {

    private static final Logger Log=LoggerFactory.getLogger(OctoberScheduler.class);
    

    @Reference
    Scheduler scheduler;

    @Activate
    public void activate(OctoberConfiguration config){
        addScheduler(config);

    }
    public void addScheduler(OctoberConfiguration config){
        Log.info("Scheduler is created....");
        if(config.enabled_scheduler()){
            ScheduleOptions scheduleOptions = scheduler.EXPR(config.experssion());
            scheduleOptions.name(config.getService_Name());
            scheduleOptions.canRunConcurrently(config.concurrent());
            scheduler.schedule(this, scheduleOptions);
        }
        

    }
    @Deactivate
    public void deactivate(OctoberConfiguration config){
        unschedule(config);

    }
    public void unschedule(OctoberConfiguration config){
        Log.info("JOb is unscheduled...");
        scheduler.unschedule(config.getService_Name());
    }



  
    @Override
    public void execute(JobContext arg0) {
        Log.info("pratice scheduler name has been Executed");
        
    }

}
