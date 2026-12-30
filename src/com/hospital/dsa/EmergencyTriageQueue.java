package com.hospital.dsa;

import com.hospital.model.Appointment;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * PriorityQueue-based Dynamic Triage Engine for Emergency Patients.
 * High-priority emergency appointments (CRITICAL -> EMERGENCY -> URGENT -> NORMAL)
 * are processed before standard consultations regardless of arrival sequence.
 *
 * Time Complexity:
 * - Insertion (Offer): O(log N)
 * - Dequeue (Poll): O(log N)
 * - Peek: O(1)
 * Space Complexity: O(N)
 */
public class EmergencyTriageQueue {

    private final PriorityQueue<Appointment> triageHeap;

    public EmergencyTriageQueue() {
        // Custom Comparator prioritizes CRITICAL -> EMERGENCY -> URGENT -> NORMAL, then appointment date/time
        this.triageHeap = new PriorityQueue<>(new AppointmentPriorityComparator());
    }

    public static class AppointmentPriorityComparator implements Comparator<Appointment> {
        @Override
        public int compare(Appointment a1, Appointment a2) {
            if (a1 == null && a2 == null) return 0;
            if (a1 == null) return 1;
            if (a2 == null) return -1;

            int w1 = a1.getPriorityWeight();
            int w2 = a2.getPriorityWeight();

            if (w1 != w2) {
                return Integer.compare(w1, w2); // Lower weight = higher triage priority
            }

            // Secondary sort: Appointment time precedence
            if (a1.getAppointmentDate() != null && a2.getAppointmentDate() != null) {
                int dateComp = a1.getAppointmentDate().compareTo(a2.getAppointmentDate());
                if (dateComp != 0) return dateComp;
            }
            if (a1.getAppointmentTime() != null && a2.getAppointmentTime() != null) {
                return a1.getAppointmentTime().compareTo(a2.getAppointmentTime());
            }
            return 0;
        }
    }

    public synchronized void enqueueEmergency(Appointment appointment) {
        if (appointment != null) {
            triageHeap.offer(appointment);
        }
    }

    public synchronized Appointment pollNextPatient() {
        return triageHeap.poll();
    }

    public synchronized Appointment peekNextPatient() {
        return triageHeap.peek();
    }

    public synchronized int size() {
        return triageHeap.size();
    }

    public synchronized boolean isEmpty() {
        return triageHeap.isEmpty();
    }

    public synchronized List<Appointment> getAllQueuedPatients() {
        List<Appointment> list = new ArrayList<>(triageHeap);
        list.sort(new AppointmentPriorityComparator());
        return list;
    }
}
