package com.example.ai.selenium.agent.service;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class WaitService {

    private static final Logger logger = LoggerFactory.getLogger(WaitService.class);
    private final BrowserService browserService;

    public WaitService(BrowserService browserService) {
        this.browserService = browserService;
    }

    public void waitForElement(String cssSelector, int timeoutInSeconds) {
        try {
            logger.info("Waiting for element with selector: '{}' for {} seconds", cssSelector, timeoutInSeconds);
            WebDriver driver = browserService.getWebDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(cssSelector)));
            logger.info("Element with selector '{}' is now visible", cssSelector);
        } catch (Exception e) {
            logger.error("Error waiting for element with selector: '{}'", cssSelector, e);
            throw new RuntimeException("Element with selector not visible after " + timeoutInSeconds + " seconds: " + cssSelector, e);
        }
    }
}
