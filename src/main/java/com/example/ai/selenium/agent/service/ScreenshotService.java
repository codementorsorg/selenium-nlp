package com.example.ai.selenium.agent.service;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class ScreenshotService {

    private static final Logger logger = LoggerFactory.getLogger(ScreenshotService.class);
    private static final String SCREENSHOT_DIR = "screenshots";

    private final BrowserService browserService;

    public ScreenshotService(BrowserService browserService) {
        this.browserService = browserService;
        // Create screenshot directory if it doesn't exist
        try {
            Files.createDirectories(Paths.get(SCREENSHOT_DIR));
        } catch (Exception e) {
            logger.error("Could not create screenshot directory: {}", SCREENSHOT_DIR, e);
        }
    }

    public String takeScreenshot(String name) {
        try {
            WebDriver driver = browserService.getWebDriver();
            TakesScreenshot ts = (TakesScreenshot) driver;
            File source = ts.getScreenshotAs(OutputType.FILE);

            String timestamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
            String fileName = name + "_" + timestamp + ".png";
            Path destination = Paths.get(SCREENSHOT_DIR, fileName);

            Files.copy(source.toPath(), destination);

            logger.info("Screenshot taken and saved to: {}", destination);
            return fileName;
        } catch (Exception e) {
            logger.error("Error taking screenshot", e);
            throw new RuntimeException("Could not take screenshot", e);
        }
    }
}
