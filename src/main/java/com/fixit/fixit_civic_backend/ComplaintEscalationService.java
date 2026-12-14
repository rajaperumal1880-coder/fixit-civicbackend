
package com.fixit.fixit_civic_backend;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ComplaintEscalationService {

    private final ComplaintRepository complaintRepository;

    public ComplaintEscalationService(
            ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    @Scheduled(fixedRate = 60000)
    public void escalateOverdueComplaints() {

        System.out.println("Escalation scheduler is running...");

        LocalDateTime deadline = LocalDateTime.now().minusMinutes(2);

        List<Complaint> complaints = complaintRepository.findAll();

        for (Complaint complaint : complaints) {

            boolean isPending =
                    "PENDING".equals(complaint.getStatus());

            boolean hasCreationTime =
                    complaint.getCreatedAt() != null;

            boolean isOverdue = hasCreationTime
                    && complaint.getCreatedAt().isBefore(deadline);

            if (isPending && isOverdue) {

                complaint.setStatus("ESCALATED");
                complaintRepository.save(complaint);

                System.out.println(
                        "Complaint ID " + complaint.getId()
                        + " has been escalated.");
            }
        }
    }
}
