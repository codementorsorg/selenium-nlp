package com.example.ai.selenium.agent.service;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AssertionService {

    private static final Logger logger = LoggerFactory.getLogger(AssertionService.class);
    private final BrowserService browserService;

    public AssertionService(BrowserService browserService) {
        this.browserService = browserService;
    }

    public boolean assertTextPresent(String cssSelector, String expectedText) {
        try {
            logger.info("Asserting text '{}' is present in element with selector '{}'", expectedText, cssSelector);
            WebDriver driver = browserService.getWebDriver();
            WebElement element = driver.findElement(By.cssSelector(cssSelector));
            String actualText = element.getText();
            boolean textMatches = actualText.contains(expectedText);

            if (textMatches) {
                logger.info("Assertion successful: Found text '{}' in element.", expectedText);
            } else {
                logger.warn("Assertion failed: Expected text '{}' but found '{}'", expectedText, actualText);
            }
            return textMatches;
        } catch (Exception e) {
            logger.error("Error during text assertion for selector '{}'", cssSelector, e);
            throw new RuntimeException("Could not assert text for selector: " + cssSelector, e);
        }
    }
}
