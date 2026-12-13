package interaction.repo;

import interaction.entity.Appointment;
import interaction.entity.AppointmentStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment,Long> {
    List<Appointment> findByDateTimeAfterAndStatusOrderByDateTimeAsc(Instant from, AppointmentStatus status);
    boolean existsByAgentIdAndDateTimeAndStatus(Long agentId, Instant dateTime, AppointmentStatus status);
}

