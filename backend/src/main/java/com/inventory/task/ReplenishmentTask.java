package com.inventory.task;

import com.inventory.entity.InTransitInventory;
import com.inventory.storage.DataStorage;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Component
public class ReplenishmentTask {

    @Scheduled(cron = "0 */1 * * * ?")
    public void checkOverdueReplenishment() {
        LocalDateTime now = LocalDateTime.now();
        for (InTransitInventory inTransit : DataStorage.IN_TRANSIT_INVENTORIES.values()) {
            if ("SHIPPED".equals(inTransit.getStatus())) {
                long minutes = ChronoUnit.MINUTES.between(inTransit.getShipTime(), now);
                if (minutes > 5) {
                    inTransit.setStatus("OVERDUE");
                }
            }
        }
    }
}
