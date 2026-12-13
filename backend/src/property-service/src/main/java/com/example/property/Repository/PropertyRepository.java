package com.example.property.Repository;

import com.example.property.Entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// الـ Repository هو اللي بيكلم الداتابيز.
// JpaRepository بيدينا جاهز: save, findAll, findById, delete, count
// ومن غير ما نكتب SQL، Spring بيفهم اسم الـ method ويعمل الـ query:
public interface PropertyRepository extends JpaRepository<Property, Long> {

    // SELECT * FROM properties WHERE status = ?
    List<Property> findByStatus(String status);

    // SELECT * FROM properties WHERE type = ?
    List<Property> findByType(String type);

    // SELECT * FROM properties WHERE location LIKE %?%  (من غير حساسية لحروف كبيرة/صغيرة)
    List<Property> findByLocationContainingIgnoreCase(String location);
}
