package com.hotel.utils;

import com.hotel.model.FoodOrder;
import com.hotel.model.ServiceTask;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ServiceSyncManager {

    private static final ServiceSyncManager INSTANCE = new ServiceSyncManager();

    private final Map<String, ExecutorService> housekeepingExecutors = new ConcurrentHashMap<>();
    private final Map<String, ExecutorService> foodExecutors = new ConcurrentHashMap<>();
    private final Set<String> activeHousekeeping = ConcurrentHashMap.newKeySet();
    private final Set<String> activeOrders = ConcurrentHashMap.newKeySet();
    private final Object housekeepingLock = new Object();
    private final Object foodLock = new Object();
    private volatile boolean initialized;

    private ServiceSyncManager() {}

    public static ServiceSyncManager getInstance() {
        return INSTANCE;
    }

    public void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        for (ServiceTask task : FileHandler.loadServiceTasks()) {
            if (!"Completed".equalsIgnoreCase(task.getStatus())) {
                enqueueHousekeeping(task);
            }
        }
        for (FoodOrder order : FileHandler.loadFoodOrders()) {
            if (!"Completed".equalsIgnoreCase(order.getStatus()) && !"Delivered".equalsIgnoreCase(order.getStage())) {
                enqueueFoodOrder(order);
            }
        }
    }

    public void enqueueHousekeeping(ServiceTask task) {
        if (!activeHousekeeping.add(task.getRequestId())) {
            return;
        }
        housekeepingExecutors
            .computeIfAbsent(task.getRoomNumber(), room -> Executors.newSingleThreadExecutor())
            .submit(() -> processHousekeeping(task.getRequestId()));
    }

    public void enqueueFoodOrder(FoodOrder order) {
        if (!activeOrders.add(order.getOrderId())) {
            return;
        }
        foodExecutors
            .computeIfAbsent(order.getRoomNumber(), room -> Executors.newSingleThreadExecutor())
            .submit(() -> processFoodOrder(order.getOrderId()));
    }

    private void processHousekeeping(String requestId) {
        try {
            ServiceTask task = updateHousekeeping(requestId, current -> {
                if (current == null || "Completed".equalsIgnoreCase(current.getStatus())) {
                    return null;
                }
                LocalDateTime now = LocalDateTime.now();
                long demoDuration = defaultHousekeepingDuration(current.getTaskType());
                long duration = current.getDurationSeconds() > 0
                    ? Math.min(current.getDurationSeconds(), demoDuration)
                    : demoDuration;
                current.setDurationSeconds(duration);
                current.setStatus("Running");
                current.setStage("Assigned");
                current.setStartedAt(now.toString());
                current.setEstimatedCompletionAt(now.plusSeconds(duration).toString());
                return current;
            });
            if (task == null) {
                return;
            }

            sleepSeconds(Math.max(1, task.getDurationSeconds() / 2));
            updateHousekeeping(requestId, current -> {
                if (current == null || "Completed".equalsIgnoreCase(current.getStatus())) {
                    return null;
                }
                current.setStatus("Running");
                current.setStage("In Progress");
                return current;
            });

            sleepSeconds(Math.max(1, task.getDurationSeconds() - Math.max(1, task.getDurationSeconds() / 2)));
            updateHousekeeping(requestId, current -> {
                if (current == null) {
                    return null;
                }
                LocalDateTime now = LocalDateTime.now();
                current.setStatus("Completed");
                current.setStage("Completed");
                current.setCompletedAt(now.toString());
                current.setEstimatedCompletionAt(now.toString());
                return current;
            });
        } finally {
            activeHousekeeping.remove(requestId);
        }
    }

    private void processFoodOrder(String orderId) {
        try {
            FoodOrder order = updateFoodOrder(orderId, current -> {
                if (current == null || "Completed".equalsIgnoreCase(current.getStatus())) {
                    return null;
                }
                LocalDateTime now = LocalDateTime.now();
                long demoDuration = defaultFoodDuration(current);
                long duration = current.getDurationSeconds() > 0
                    ? Math.min(current.getDurationSeconds(), demoDuration)
                    : demoDuration;
                current.setDurationSeconds(duration);
                current.setStatus("Running");
                current.setStage("Preparing");
                current.setStartedAt(now.toString());
                current.setEstimatedCompletionAt(now.plusSeconds(duration).toString());
                return current;
            });
            if (order == null) {
                return;
            }

            sleepSeconds(Math.max(1, order.getDurationSeconds() / 2));
            updateFoodOrder(orderId, current -> {
                if (current == null || "Completed".equalsIgnoreCase(current.getStatus())) {
                    return null;
                }
                current.setStatus("Running");
                current.setStage("Out for Delivery");
                return current;
            });

            sleepSeconds(Math.max(1, order.getDurationSeconds() - Math.max(1, order.getDurationSeconds() / 2)));
            updateFoodOrder(orderId, current -> {
                if (current == null) {
                    return null;
                }
                LocalDateTime now = LocalDateTime.now();
                current.setStatus("Completed");
                current.setStage("Delivered");
                current.setCompletedAt(now.toString());
                current.setEstimatedCompletionAt(now.toString());
                return current;
            });
        } finally {
            activeOrders.remove(orderId);
        }
    }

    private ServiceTask updateHousekeeping(String requestId, TaskUpdater<ServiceTask> updater) {
        synchronized (housekeepingLock) {
            List<ServiceTask> tasks = FileHandler.loadServiceTasks();
            for (ServiceTask task : tasks) {
                if (task.getRequestId().equals(requestId)) {
                    ServiceTask updated = updater.apply(task);
                    FileHandler.saveServiceTasks(tasks);
                    return updated;
                }
            }
            return null;
        }
    }

    private FoodOrder updateFoodOrder(String orderId, TaskUpdater<FoodOrder> updater) {
        synchronized (foodLock) {
            List<FoodOrder> orders = FileHandler.loadFoodOrders();
            for (FoodOrder order : orders) {
                if (order.getOrderId().equals(orderId)) {
                    FoodOrder updated = updater.apply(order);
                    FileHandler.saveFoodOrders(orders);
                    return updated;
                }
            }
            return null;
        }
    }

    private long defaultHousekeepingDuration(String taskType) {
        if ("Maintenance".equalsIgnoreCase(taskType)) {
            return 7L;
        }
        if ("Linen Change".equalsIgnoreCase(taskType)) {
            return 6L;
        }
        return 6L;
    }

    private long defaultFoodDuration(FoodOrder order) {
        return 6L;
    }

    private void sleepSeconds(long seconds) {
        try {
            Thread.sleep(Duration.ofSeconds(seconds).toMillis());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    @FunctionalInterface
    private interface TaskUpdater<T> {
        T apply(T current);
    }
}
