package com.example.property;
import com.example.property.db.DatabaseCreator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;

// نقطة البداية: شغّل الكلاس ده (Run) والتطبيق يقوم
@SpringBootApplication
public class PropertyApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(PropertyApplication.class);

        // الـ listener ده بيشتغل بعد ما Spring يقرا application.properties
        // وقبل ما يتصل بالداتابيز، فنعمل الداتابيز الأول لو مش موجودة.
        app.addListeners((ApplicationListener<ApplicationEnvironmentPreparedEvent>) event -> {
            Environment env = event.getEnvironment();
            if (env.getProperty("property.create-database", Boolean.class, true)) {
                DatabaseCreator.createIfNotExists(
                        env.getProperty("spring.datasource.url"),
                        env.getProperty("spring.datasource.username"),
                        env.getProperty("spring.datasource.password"));
            }
        });

        app.run(args);
    }
}
