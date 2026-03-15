package com.pdelebarre.guitartutorial.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Data
public class TutorialsConfig {

    @Value("${tutorials.path:/tutorials}")
    private String tutorialsPath;
}
