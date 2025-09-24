package com.example.ai.selenium.agent.service;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ElementService {

    private static final Logger logger = LoggerFactory.getLogger(ElementService.class);
    private final BrowserService browserService;

    public ElementService(BrowserService browserService) {
        this.browserService = browserService;
    }

    public void clickElement(String cssSelector) {
        try {
            logger.info("Attempting to click element with selector: '{}'", cssSelector);
            WebDriver driver = browserService.getWebDriver();
            WebElement element = findElement(driver, cssSelector);
            element.click();
            logger.info("Successfully clicked element with selector: '{}'", cssSelector);
        } catch (Exception e) {
            logger.error("Error clicking element with selector: '{}'", cssSelector, e);
            throw new RuntimeException("Could not click element with selector: " + cssSelector, e);
        }
    }

    public void typeText(String cssSelector, String text) {
        try {
            logger.info("Attempting to type text '{}' into element with selector: '{}'", text, cssSelector);
            WebDriver driver = browserService.getWebDriver();
            WebElement element = findElement(driver, cssSelector);
            element.clear();
            element.sendKeys(text);
            logger.info("Successfully typed text into element with selector: '{}'", cssSelector);
        } catch (Exception e) {
            logger.error("Error typing text into element with selector: '{}'", cssSelector, e);
            throw new RuntimeException("Could not type text into element with selector: " + cssSelector, e);
        }
    }

    private WebElement findElement(WebDriver driver, String cssSelector) {
        try {
            return driver.findElement(By.cssSelector(cssSelector));
        } catch (org.openqa.selenium.NoSuchElementException e) {
            logger.warn("Element not found with selector: {}", cssSelector);
            throw e;
        }
    }
}
