package com.example.property.service;

import com.example.property.Entity.Property;
import com.example.property.Repository.PropertyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// الـ Service فيه منطق الشغل (الشروط والقواعد).
// الـ Controller بينادي عليه، وهو بينادي على الـ Repository.
@Service
public class PropertyService {

    private final PropertyRepository repository;

    // Spring بيبعت الـ repository لوحده (اسمها Dependency Injection)
    public PropertyService(PropertyRepository repository) {
        this.repository = repository;
    }

    public List<Property> getAll() {
        return repository.findAll();
    }

    public Property getById(Long id) {
        // لو مفيش عقار بالـ id ده نرجّع خطأ 404
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Property not found with id " + id));
    }

    public Property create(Property property) {
        checkData(property);
        property.setId(null);              // الداتابيز هي اللي بتحدد الـ id
        property.setStatus("AVAILABLE");   // أي عقار جديد بيبدأ متاح
        return repository.save(property);
    }

    public Property update(Long id, Property newData) {
        checkData(newData);
        Property property = getById(id);
        property.setTitle(newData.getTitle());
        property.setType(newData.getType());
        property.setPrice(newData.getPrice());
        property.setArea(newData.getArea());
        property.setBedrooms(newData.getBedrooms());
        property.setLocation(newData.getLocation());
        property.setDescription(newData.getDescription());
        return repository.save(property);  // save على id موجود = update
    }

    // الـ Deal Service هو اللي هينادي على الـ method دي (RESERVED / SOLD / AVAILABLE)
    public Property changeStatus(Long id, String status) {
        String newStatus = status.toUpperCase();
        if (!newStatus.equals("AVAILABLE") && !newStatus.equals("RESERVED") && !newStatus.equals("SOLD")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Status must be AVAILABLE, RESERVED or SOLD");
        }

        Property property = getById(id);
        // العقار اللي اتباع مينفعش حالته تتغير تاني
        if (property.getStatus().equals("SOLD")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This property is already SOLD");
        }

        property.setStatus(newStatus);
        return repository.save(property);
    }

    public void delete(Long id) {
        Property property = getById(id);
        repository.delete(property);
    }

    public List<Property> getByStatus(String status) {
        return repository.findByStatus(status.toUpperCase());
    }

    public List<Property> getByType(String type) {
        return repository.findByType(type.toUpperCase());
    }

    public List<Property> searchByLocation(String location) {
        return repository.findByLocationContainingIgnoreCase(location);
    }

    // تحقق بسيط من البيانات قبل الحفظ
    private void checkData(Property property) {
        if (property.getTitle() == null || property.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        if (property.getPrice() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Price must be greater than 0");
        }
        if (property.getLocation() == null || property.getLocation().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location is required");
        }
    }
}
