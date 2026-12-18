package com.campusharmony.util;

/**
 * Demonstrates Core Java Multithreading:
 * - Thread & Runnable, start(), sleep(), join(), priorities, daemon thread, lifecycle state
 * - synchronized method preventing race conditions (with StringBuffer)
 * - wait() and notify() for simple producer-consumer coordination
 */
public class AttendanceThreadHelper {

    // Shared resource protected with synchronized keyword
    public static class SharedAttendanceCounter {
        private int totalProcessed = 0;
        private final StringBuffer logBuffer = new StringBuffer(); // Thread-safe buffer

        public synchronized void markBatch(String threadName, int count) {
            for (int i = 0; i < count; i++) {
                totalProcessed++;
            }
            logBuffer.append(threadName).append(" processed ").append(count).append(" records.\n");
        }

        public synchronized int getTotalProcessed() {
            return totalProcessed;
        }

        public String getLogs() {
            return logBuffer.toString();
        }
    }

    // Runnable worker updating shared counter
    public static class AttendanceWorker implements Runnable {
        private final SharedAttendanceCounter counter;
        private final int records;

        public AttendanceWorker(SharedAttendanceCounter counter, int records) {
            this.counter = counter;
            this.records = records;
        }

        @Override
        public void run() {
            try {
                Thread.sleep(50); // TIMED_WAITING state
                counter.markBatch(Thread.currentThread().getName(), records);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // Producer-Consumer buffer demonstrating wait() and notify()
    public static class NoticeChannel {
        private String noticeMessage;
        private boolean hasNotice = false;

        public synchronized void publishNotice(String message) {
            while (hasNotice) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            this.noticeMessage = message;
            this.hasNotice = true;
            notify();
        }

        public synchronized String readNotice() {
            while (!hasNotice) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return "";
                }
            }
            hasNotice = false;
            notify();
            return noticeMessage;
        }
    }

    public static String runDemo() {
        SharedAttendanceCounter counter = new SharedAttendanceCounter();
        Thread t1 = new Thread(new AttendanceWorker(counter, 25), "CSE-A-Thread");
        Thread t2 = new Thread(new AttendanceWorker(counter, 25), "CSE-B-Thread");
        t1.setPriority(Thread.NORM_PRIORITY);
        t2.setPriority(Thread.MAX_PRIORITY);

        Thread.State beforeStart = t1.getState(); // NEW
        t1.start();
        t2.start();

        // Daemon monitor thread
        Thread daemon = new Thread(() -> {
            try {
                Thread.sleep(20);
            } catch (InterruptedException ignored) {
            }
        }, "Monitor-Daemon");
        daemon.setDaemon(true);
        daemon.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Producer-Consumer wait/notify test
        NoticeChannel channel = new NoticeChannel();
        final StringBuilder received = new StringBuilder();

        Thread producer = new Thread(() -> channel.publishNotice("Attendance locked for Semester 3"));
        Thread consumer = new Thread(() -> received.append(channel.readNotice()));
        producer.start();
        consumer.start();
        try {
            producer.join();
            consumer.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return "Initial State: " + beforeStart
                + " | Final State: " + t1.getState()
                + " | Total Processed: " + counter.getTotalProcessed()
                + "\n" + counter.getLogs()
                + "Producer-Consumer Notice: " + received;
    }
}
