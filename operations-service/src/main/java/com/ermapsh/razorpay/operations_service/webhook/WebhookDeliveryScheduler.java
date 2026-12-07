package com.ermapsh.razorpay.operations_service.webhook;

import com.ermapsh.razorpay.common_lib.enums.WebhookEventStatus;
import com.ermapsh.razorpay.operations_service.entity.WebhookEvent;
import com.ermapsh.razorpay.operations_service.repository.WebhookEventRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebhookDeliveryScheduler {

    private final WebhookRetryQueue retryQueue;
    private final WebhookEventRepository eventRepository;
    private final WebhookDeliveryExecutor deliveryExecutor;

    private ExecutorService virtualThreadExecutor;

    @Value("${app.webhook.delivery.poll-size:100}")
    private int batchSize;

    @PostConstruct
    void init() {
        virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();
    }

    @PreDestroy
    void shutdown() {
        virtualThreadExecutor.shutdown();
    }

    //    Normal Scheduler
    @Scheduled(fixedDelay = 1000)
    @SchedulerLock(name = "operations-service-webhook-delivery-poll-and-deliver", lockAtMostFor = "10s", lockAtLeastFor = "1s")
    public void pollAndDeliver() {
        Set<UUID> dues = retryQueue.pollDue(batchSize);
        log.info("WebhookDeliveryScheduler dues are: {}", dues.size());
        if (dues.isEmpty()) return;

        for (UUID webhookEventId : dues) {
            virtualThreadExecutor.submit(() -> {
                deliveryExecutor.deliver(webhookEventId);
            });
        }
    }

    //    only get pending webhook event from database
    @Scheduled(fixedDelay = 10000)
    @SchedulerLock(name = "operations-service-webhook-delivery-reconcile-from-db", lockAtMostFor = "10s", lockAtLeastFor = "1s")
    public void reconcileFromDatabase() {
        LocalDateTime now = LocalDateTime.now();
        List<WebhookEvent> dues = eventRepository.
                findByWebhookEventStatusAndNextRetryAtBefore(WebhookEventStatus.PENDING, now);

        for (WebhookEvent event : dues) {
            retryQueue.enqueueIfAbsent(event.getId(), event.getNextRetryAt());
        }

    }
}
