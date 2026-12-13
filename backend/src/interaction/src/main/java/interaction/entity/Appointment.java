package interaction.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="appointments")
public class Appointment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private Long clientId;
    private Long propertyId;
    @Column(nullable=false) private Long agentId;
    @Column(name="date_time", nullable=false) private Instant dateTime;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private AppointmentStatus status=AppointmentStatus.SCHEDULED;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private AppointmentType type;
    protected Appointment() {}
    public Appointment(Long clientId, Long propertyId, Long agentId, Instant dateTime, AppointmentType type) {
        this.clientId=clientId; this.propertyId=propertyId; this.agentId=agentId; this.dateTime=dateTime; this.type=type;
    }
    public Long getId(){return id;} public Long getClientId(){return clientId;} public Long getPropertyId(){return propertyId;}
    public Long getAgentId(){return agentId;} public Instant getDateTime(){return dateTime;}
    public AppointmentStatus getStatus(){return status;} public AppointmentType getType(){return type;}
    public void setStatus(AppointmentStatus status){this.status=status;}
}

