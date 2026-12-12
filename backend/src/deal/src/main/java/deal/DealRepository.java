package deal;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DealRepository extends JpaRepository<Deal, Long> {
    List<Deal> findByClientId(Long clientId);
    List<Deal> findByAgentId(Long agentId);
}

