package com.example.Employee_Management.config;

import java.util.Properties;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

import com.example.Employee_Management.Util.RegistryReader;

@Configuration
public class RegistryPropertyConfig {

    @Bean
    public static PropertySourcesPlaceholderConfigurer properties() {

        PropertySourcesPlaceholderConfigurer configurer =
                new PropertySourcesPlaceholderConfigurer();

        Properties props = new Properties();

        String value =
                RegistryReader.getGoogleFormLink();

        props.put("googleFormLink", value);

        configurer.setProperties(props);

        return configurer;
    }
}
