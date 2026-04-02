package com.vmachohan.fleet_control.repository;

import com.vmachohan.fleet_control.model.WorkZone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkZoneRepository extends JpaRepository<WorkZone, Long> {
    List<WorkZone> findByActiveTrue();
}
