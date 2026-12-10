package eu.ill.visa.business.scheduler;


import eu.ill.visa.business.services.InstanceDesktopSessionService;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@ApplicationScoped
public class CleanupDefunctInstanceSessionsJob {

    private static final Logger logger = LoggerFactory.getLogger(CleanupDefunctInstanceSessionsJob.class);

    private final InstanceDesktopSessionService instanceDesktopSessionService;

    @Inject
    public CleanupDefunctInstanceSessionsJob(final InstanceDesktopSessionService instanceDesktopSessionService) {
        this.instanceDesktopSessionService = instanceDesktopSessionService;
    }

    // Run every minute
    @Scheduled(cron="15 * * ? * *",  concurrentExecution = Scheduled.ConcurrentExecution.SKIP, skipExecutionIf = SchedulerNotEnabled.class)
    public void execute() {
        logger.debug("Executing defunct instance desktop session cleanup job...");

        long count = this.instanceDesktopSessionService.handleAllDefunct();
        if (count == 0) {
            logger.debug("... no defunct instance desktop sessions");

        } else {
            logger.info("Removed {} defunct instance desktop sessions", count);
        }
    }
}
