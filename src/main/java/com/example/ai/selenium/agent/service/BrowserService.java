package com.example.ai.selenium.agent.service;

import com.example.ai.selenium.agent.config.SeleniumConfig;
import io.github.bonigarcia.wdm.WebDriverManager;
import jakarta.annotation.PreDestroy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class BrowserService {

    private static final Logger logger = LoggerFactory.getLogger(BrowserService.class);

    private final SeleniumConfig seleniumConfig;
    private final ThreadLocal<WebDriver> webDriverThreadLocal = new ThreadLocal<>();

    public BrowserService(SeleniumConfig seleniumConfig) {
        this.seleniumConfig = seleniumConfig;
    }

    public WebDriver getWebDriver() {
        if (webDriverThreadLocal.get() == null) {
            startBrowser();
        }
        return webDriverThreadLocal.get();
    }

    public void startBrowser() {
        String browser = seleniumConfig.getBrowser();
        logger.info("Starting browser: {}", browser);

        WebDriver driver;
        if ("chrome".equalsIgnoreCase(browser)) {
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver();
        } else if ("firefox".equalsIgnoreCase(browser)) {
            WebDriverManager.firefoxdriver().setup();
            driver = new FirefoxDriver();
        } else {
            throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
        driver.manage().window().maximize();
        webDriverThreadLocal.set(driver);
        logger.info("Browser started successfully. Session ID: {}", ((org.openqa.selenium.remote.RemoteWebDriver) driver).getSessionId());
    }

    public void closeBrowser() {
        WebDriver driver = webDriverThreadLocal.get();
        if (driver != null) {
            logger.info("Closing browser. Session ID: {}", ((org.openqa.selenium.remote.RemoteWebDriver) driver).getSessionId());
            driver.quit();
            webDriverThreadLocal.remove();
            logger.info("Browser closed successfully.");
        }
    }

    @PreDestroy
    public void cleanup() {
        // This is a failsafe to ensure the browser is closed when the application shuts down.
        // The primary close mechanism should be an explicit call in the chat session.
        closeBrowser();
    }
}
