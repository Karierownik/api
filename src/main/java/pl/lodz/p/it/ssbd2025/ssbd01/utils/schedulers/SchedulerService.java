package pl.lodz.p.it.ssbd2025.ssbd01.utils.schedulers;

import lombok.AllArgsConstructor;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.LoggingAspect;

import java.time.Instant;

@Service
@AllArgsConstructor
public class SchedulerService {

    private final TaskScheduler taskScheduler;

    public void schedule(Runnable task, Instant startTime) {

        taskScheduler.schedule(()->{
                    LoggingAspect.logScheduledStart();
                    task.run();
                    LoggingAspect.endTransaction();
                },
                startTime);
    }

}
