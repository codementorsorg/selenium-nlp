package com.example.ai.selenium.agent.service;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NavigationService {

    private static final Logger logger = LoggerFactory.getLogger(NavigationService.class);
    private final BrowserService browserService;

    public NavigationService(BrowserService browserService) {
        this.browserService = browserService;
    }

    public void navigateTo(String url) {
        try {
            logger.info("Navigating to URL: {}", url);
            WebDriver driver = browserService.getWebDriver();
            driver.get(url);
            logger.info("Successfully navigated to {}", url);
        } catch (Exception e) {
            logger.error("Error navigating to URL: {}", url, e);
            throw new RuntimeException("Could not navigate to URL: " + url, e);
        }
    }
}
