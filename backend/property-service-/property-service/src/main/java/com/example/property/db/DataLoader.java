package com.example.property.db;

import com.example.property.Entity.Property;
import com.example.property.Repository.PropertyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// الكلاس ده بيشتغل مرة واحدة لما التطبيق يقوم.
// لو الجدول فاضي بيضيف 3 عقارات تجريبية عشان تلاقي بيانات تجرب عليها.
@Component
public class DataLoader implements CommandLineRunner {

    private final PropertyRepository repository;

    public DataLoader(PropertyRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(new Property("Apartment in New Cairo", "APARTMENT", 2500000, 150, 3,
                    "New Cairo", "Third floor, finished, close to services"));
            repository.save(new Property("Villa in Sheikh Zayed", "VILLA", 9000000, 400, 5,
                    "Sheikh Zayed", "Standalone villa with garden"));
            repository.save(new Property("Shop in Nasr City", "COMMERCIAL", 3200000, 80, 0,
                    "Nasr City", "Ground floor shop on main street"));
            System.out.println("Sample properties added to the database.");
        }
    }
}
