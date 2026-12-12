package com.example.property.controller;

import com.example.property.Entity.Property;
import com.example.property.dto.reqst;
import com.example.property.service.PropertyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// الـ Controller بيستقبل الطلبات (HTTP requests) ويرجّع الرد JSON.
// كل الروابط هنا بتبدأ بـ /properties
@RestController
@RequestMapping("/properties")
public class PropertyController {

    private final PropertyService service;

    public PropertyController(PropertyService service) {
        this.service = service;
    }

    // GET /properties  -> كل العقارات
    @GetMapping
    public List<Property> getAll() {
        return service.getAll();
    }

    // GET /properties/5  -> عقار واحد
    @GetMapping("/{id}")
    public Property getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // POST /properties  -> إضافة عقار (البيانات في الـ body بصيغة JSON)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Property create(@Valid @RequestBody reqst request) {
        // @Valid بتشغّل التحقق اللي في الـ DTO، وبعدين نحوّله لـ Property للـ Service
        return service.create(request.toEntity());
    }

    // PUT /properties/5  -> تعديل عقار
    @PutMapping("/{id}")
    public Property update(@PathVariable Long id, @Valid @RequestBody reqst request) {
        return service.update(id, request.toEntity());
    }

    // PUT /properties/5/status/RESERVED  -> تغيير الحالة
    @PutMapping("/{id}/status/{status}")
    public Property changeStatus(@PathVariable Long id, @PathVariable String status) {
        return service.changeStatus(id, status);
    }

    // DELETE /properties/5  -> حذف
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // GET /properties/status/AVAILABLE  -> العقارات حسب الحالة
    @GetMapping("/status/{status}")
    public List<Property> getByStatus(@PathVariable String status) {
        return service.getByStatus(status);
    }

    // GET /properties/type/VILLA  -> العقارات حسب النوع
    @GetMapping("/type/{type}")
    public List<Property> getByType(@PathVariable String type) {
        return service.getByType(type);
    }

    // GET /properties/search?location=cairo  -> بحث بالمنطقة
    @GetMapping("/search")
    public List<Property> search(@RequestParam String location) {
        return service.searchByLocation(location);
    }
}
