package eu.ill.visa.business.scheduler;

import eu.ill.visa.business.services.ClientAuthenticationTokenService;
import eu.ill.visa.core.entity.ClientAuthenticationToken;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@ApplicationScoped
public class ClientAuthenticationTokenDeleteJob {

    private static final Logger logger = LoggerFactory.getLogger(ClientAuthenticationTokenDeleteJob.class);
    private final ClientAuthenticationTokenService clientAuthenticationTokenService;

    @Inject
    public ClientAuthenticationTokenDeleteJob(ClientAuthenticationTokenService clientAuthenticationTokenService) {
        this.clientAuthenticationTokenService = clientAuthenticationTokenService;
    }

    // Run every minute
    @Scheduled(cron="0 * * * * ?",  concurrentExecution = Scheduled.ConcurrentExecution.SKIP, skipExecutionIf = SchedulerNotEnabled.class)
    public void execute() {
        final AtomicInteger count = new AtomicInteger(0);
        final List<ClientAuthenticationToken> tokens = this.clientAuthenticationTokenService.getAll();
        tokens.stream().filter(token -> token.isExpired(300)).forEach(token -> {
            clientAuthenticationTokenService.delete(token);
            count.incrementAndGet();
        });
        logger.debug("Removed {} expired client authentication tokens", count);
    }
}
