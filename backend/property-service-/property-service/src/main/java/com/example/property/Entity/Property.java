package com.example.property.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// @Entity معناها: الكلاس ده بيتحول لجدول في الداتابيز
// كل متغير (field) بيبقى عمود (column) في الجدول
@Entity
@Table(name = "properties")
public class Property {

    // المفتاح الأساسي (Primary Key) والداتابيز بتزوده لوحدها 1, 2, 3 ...
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;        // مثال: شقة في التجمع
    private String type;         // APARTMENT / VILLA / COMMERCIAL
    private double price;        // السعر
    private double area;         // المساحة بالمتر
    private int bedrooms;        // عدد الغرف
    private String location;     // المنطقة
    private String description;  // وصف
    private String status;       // AVAILABLE / RESERVED / SOLD

    // JPA محتاجة constructor فاضي
    public Property() {
    }

    // constructor للتسهيل لما نعمل بيانات تجريبية
    public Property(String title, String type, double price, double area,
                    int bedrooms, String location, String description) {
        this.title = title;
        this.type = type;
        this.price = price;
        this.area = area;
        this.bedrooms = bedrooms;
        this.location = location;
        this.description = description;
        this.status = "AVAILABLE";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getArea() { return area; }
    public void setArea(double area) { this.area = area; }

    public int getBedrooms() { return bedrooms; }
    public void setBedrooms(int bedrooms) { this.bedrooms = bedrooms; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
