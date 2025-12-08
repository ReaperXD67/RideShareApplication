package org.example.rideshare.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "rides")
public class Ride {
    @Id
    private String id;
    private String userId; // Passenger ID
    private String driverId; // Driver ID (nullable initially)
    private String pickupLocation;
    private String dropLocation;
    private String status; // REQUESTED / ACCEPTED / COMPLETED
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum Status {
        REQUESTED, ACCEPTED, COMPLETED
    }
}
