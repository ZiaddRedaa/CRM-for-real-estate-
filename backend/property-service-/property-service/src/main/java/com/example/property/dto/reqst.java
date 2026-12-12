package com.example.property.dto;

import com.example.property.Entity.Property;
import jakarta.validation.constraints.*;

// الـ DTO بيمثل الـ JSON اللي العميل (Postman / الـ Frontend) بيبعته في POST و PUT.
// الـ annotations بتتأكد من البيانات قبل ما توصل للـ Service،
// ولو في حاجة غلط بيرجع 400 برسالة واضحة (شوف GlobalExceptionHandler).
// ملاحظة: الـ id والـ status مش موجودين هنا عن قصد، لأن الـ Service هو اللي بيحددهم.
public record reqst(

        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must be at most 255 characters")
        String title,

        @NotBlank(message = "Type is required")
        @Pattern(regexp = "APARTMENT|VILLA|COMMERCIAL|LAND",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "Type must be APARTMENT, VILLA, COMMERCIAL or LAND")
        String type,

        // Double (مش double) عشان لو الحقل ناقص نعرف، بدل ما يتحول لـ 0 لوحده
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than 0")
        Double price,

        @NotNull(message = "Area is required")
        @Positive(message = "Area must be greater than 0")
        Double area,

        @NotNull(message = "Bedrooms is required")
        @PositiveOrZero(message = "Bedrooms cannot be negative")
        Integer bedrooms,

        @NotBlank(message = "Location is required")
        @Size(max = 255, message = "Location must be at most 255 characters")
        String location,

        @Size(max = 255, message = "Description must be at most 255 characters")
        String description
) {

    // بيحوّل الـ DTO لـ Property عشان نبعته للـ Service زي ما هو
    public Property toEntity() {
        Property property = new Property();
        property.setTitle(title);
        property.setType(type.toUpperCase());   // نخزّن النوع بحروف كبيرة عشان البحث /properties/type/VILLA يلاقيه
        property.setPrice(price);
        property.setArea(area);
        property.setBedrooms(bedrooms);
        property.setLocation(location);
        property.setDescription(description);
        return property;
    }
}
