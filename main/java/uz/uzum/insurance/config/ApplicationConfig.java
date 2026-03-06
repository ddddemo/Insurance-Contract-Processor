package uz.uzum.insurance.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import uz.uzum.insurance.insuranceexternalprocessor.InsuranceExternalProcessorProperties;
import uz.uzum.insurance.uzumid.UzumIdProperties;

@Configuration
@EnableCaching
@EnableConfigurationProperties(value = {
        UzumIdProperties.class,
        InsuranceExternalProcessorProperties.class
})
public class ApplicationConfig {
}
