package com.marketing.instaseed.config;

import io.github.bonigarcia.wdm.WebDriverManager;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
@Slf4j
public class SeleniumConfig {

    @Value("${selenium.remote-debugging-port:9222}")
    private int remoteDebuggingPort;

    @Value("${selenium.debugger-address:localhost:9222}")
    private String debuggerAddress;

    @PostConstruct
    public void setupDriver() {
        WebDriverManager.chromedriver().setup();
        log.info("ChromeDriver setup complete. Will connect to existing browser at: {}", debuggerAddress);
    }

    @Bean
    @Scope("prototype")
    public WebDriver webDriver() {
        return connectToExistingChrome();
    }

    private WebDriver connectToExistingChrome() {
        ChromeOptions options = new ChromeOptions();

        // Connect to existing Chrome instance with remote debugging
        options.setExperimentalOption("debuggerAddress", debuggerAddress);

        log.info("Connecting to existing Chrome browser at: {}", debuggerAddress);

        return new ChromeDriver(options);
    }
}
