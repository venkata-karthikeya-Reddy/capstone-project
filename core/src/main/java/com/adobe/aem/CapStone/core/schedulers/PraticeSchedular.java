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

import com.adobe.aem.CapStone.core.services.DecemberSchedularConfiguration;


@Component(service = Runnable.class,immediate = true)
@Designate(ocd = DecemberSchedularConfiguration.class)
public class PraticeSchedular implements Runnable {

    private static final Logger Log = LoggerFactory.getLogger(PraticeSchedular.class);

    @Reference
    Scheduler schedular;

    public void addScheular(DecemberSchedularConfiguration config){

        if (config.enable()) {
            Log.info("Schedular Has Been Created");
            ScheduleOptions scheduleoptions = schedular.EXPR(config.cronExpression());
            ScheduleOptions name = scheduleoptions.name(config.get_ServiceName());
            scheduleoptions.canRunConcurrently(config.concurrent());
            schedular.schedule(this, name);                    
        }              

    }


    @Activate
    public void activate(DecemberSchedularConfiguration config){

        addScheular(config);

    }

    public void removeSchedualer(DecemberSchedularConfiguration config){
        Log.info("Task Has been Unschedulaed...");
        schedular.unschedule(config.get_ServiceName());
    }


    @Deactivate
    public void deactivate(DecemberSchedularConfiguration config){
        removeSchedualer(config);
    }

    @Override
    public void run() {
        Log.info("Schedular Has Been Executed Successfully...");        
    }

}
