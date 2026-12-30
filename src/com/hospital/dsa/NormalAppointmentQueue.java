package com.hospital.dsa;

import com.hospital.model.Appointment;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * LinkedList-based FIFO Queue for Normal Consultation Waiting Patients.
 * Enforces strict First-In, First-Out fairness for non-emergency consultations.
 *
 * Time Complexity:
 * - Enqueue (Offer): O(1)
 * - Dequeue (Poll): O(1)
 * - Peek: O(1)
 * Space Complexity: O(N)
 */
public class NormalAppointmentQueue {

    private final Queue<Appointment> normalQueue;

    public NormalAppointmentQueue() {
        this.normalQueue = new LinkedList<>();
    }

    public synchronized void enqueue(Appointment appointment) {
        if (appointment != null) {
            normalQueue.offer(appointment);
        }
    }

    public synchronized Appointment dequeue() {
        return normalQueue.poll();
    }

    public synchronized Appointment peek() {
        return normalQueue.peek();
    }

    public synchronized int size() {
        return normalQueue.size();
    }

    public synchronized boolean isEmpty() {
        return normalQueue.isEmpty();
    }

    public synchronized List<Appointment> getQueueSnapshot() {
        return new ArrayList<>(normalQueue);
    }
}
