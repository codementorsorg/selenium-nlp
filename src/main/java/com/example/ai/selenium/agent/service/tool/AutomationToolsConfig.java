package com.example.ai.selenium.agent.service.tool;

import com.example.ai.selenium.agent.service.*;
import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class AutomationToolsConfig {

    private static final Logger logger = LoggerFactory.getLogger(AutomationToolsConfig.class);

    @Bean
    @Description("Navigate to a specific URL in the web browser.")
    public Function<NavigateToRequest, String> navigateTo(NavigationService navigationService) {
        return request -> {
            try {
                navigationService.navigateTo(request.url);
                return "Successfully navigated to " + request.url;
            } catch (Exception e) {
                logger.error("Error navigating to URL: {}", request.url, e);
                return "Failed to navigate to " + request.url + ". Error: " + e.getMessage();
            }
        };
    }

    @Bean
    @Description("Click on a web element found by a CSS selector.")
    public Function<ElementRequest, String> clickElement(ElementService elementService) {
        return request -> {
            try {
                elementService.clickElement(request.cssSelector);
                return "Successfully clicked element with selector: " + request.cssSelector;
            } catch (Exception e) {
                logger.error("Error clicking element: {}", request.cssSelector, e);
                return "Failed to click element with selector: " + request.cssSelector + ". Error: " + e.getMessage();
            }
        };
    }

    @Bean
    @Description("Type text into a web element found by a CSS selector.")
    public Function<TypeTextRequest, String> typeText(ElementService elementService) {
        return request -> {
            try {
                elementService.typeText(request.cssSelector, request.text);
                return "Successfully typed '" + request.text + "' into element with selector: " + request.cssSelector;
            } catch (Exception e) {
                logger.error("Error typing text into element: {}", request.cssSelector, e);
                return "Failed to type text into element with selector: " + request.cssSelector + ". Error: " + e.getMessage();
            }
        };
    }

    @Bean
    @Description("Wait for a web element to be visible on the page, found by a CSS selector.")
    public Function<WaitForElementRequest, String> waitForElement(WaitService waitService) {
        return request -> {
            try {
                waitService.waitForElement(request.cssSelector, request.timeoutInSeconds);
                return "Element with selector '" + request.cssSelector + "' is now visible.";
            } catch (Exception e) {
                logger.error("Error waiting for element: {}", request.cssSelector, e);
                return "Element with selector '" + request.cssSelector + "' was not visible after " + request.timeoutInSeconds + " seconds. Error: " + e.getMessage();
            }
        };
    }

    @Bean
    @Description("Assert that an element found by a CSS selector contains the expected text.")
    public Function<AssertTextRequest, String> assertTextPresent(AssertionService assertionService) {
        return request -> {
            try {
                boolean result = assertionService.assertTextPresent(request.cssSelector, request.expectedText);
                if (result) {
                    return "Assertion successful: Found text '" + request.expectedText + "' in element with selector: " + request.cssSelector;
                } else {
                    return "Assertion failed: Did not find text '" + request.expectedText + "' in element with selector: " + request.cssSelector;
                }
            } catch (Exception e) {
                logger.error("Error asserting text in element: {}", request.cssSelector, e);
                return "Failed to assert text in element " + request.cssSelector + ". Error: " + e.getMessage();
            }
        };
    }

    @Bean
    @Description("Take a screenshot of the current browser page and save it with a given name.")
    public Function<ScreenshotRequest, String> screenshot(ScreenshotService screenshotService) {
        return request -> {
            try {
                String fileName = screenshotService.takeScreenshot(request.name);
                return "Screenshot taken and saved as: " + fileName;
            } catch (Exception e) {
                logger.error("Error taking screenshot named: {}", request.name, e);
                return "Failed to take screenshot. Error: " + e.getMessage();
            }
        };
    }

    @Bean
    @Description("Closes the web browser, ending the current session.")
    public Function<CloseBrowserRequest, String> closeBrowser(BrowserService browserService) {
        return request -> {
            try {
                browserService.closeBrowser();
                return "Browser closed successfully.";
            } catch (Exception e) {
                logger.error("Error closing browser", e);
                return "Failed to close browser. Error: " + e.getMessage();
            }
        };
    }

    // --- Request and Response Record Classes for JSON mapping ---

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("A request to navigate to a URL.")
    public record NavigateToRequest(
            @JsonProperty(required = true, value = "url")
            @JsonPropertyDescription("The full URL to navigate to (e.g., 'https://www.google.com').")
            String url
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("A request that targets a web element using a CSS selector.")
    public record ElementRequest(
            @JsonProperty(required = true, value = "cssSelector")
            @JsonPropertyDescription("The CSS selector to find the web element (e.g., '#username', 'button.btn-primary').")
            String cssSelector
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("A request to type text into a web element.")
    public record TypeTextRequest(
            @JsonProperty(required = true, value = "cssSelector")
            @JsonPropertyDescription("The CSS selector to find the web element.")
            String cssSelector,
            @JsonProperty(required = true, value = "text")
            @JsonPropertyDescription("The text to type into the element.")
            String text
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("A request to wait for a web element to become visible.")
    public record WaitForElementRequest(
            @JsonProperty(required = true, value = "cssSelector")
            @JsonPropertyDescription("The CSS selector of the element to wait for.")
            String cssSelector,
            @JsonProperty(required = true, value = "timeoutInSeconds")
            @JsonPropertyDescription("The maximum time to wait, in seconds.")
            int timeoutInSeconds
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("A request to assert that an element contains specific text.")
    public record AssertTextRequest(
            @JsonProperty(required = true, value = "cssSelector")
            @JsonPropertyDescription("The CSS selector of the element to check.")
            String cssSelector,
            @JsonProperty(required = true, value = "expectedText")
            @JsonPropertyDescription("The text that is expected to be present within the element.")
            String expectedText
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("A request to take a screenshot.")
    public record ScreenshotRequest(
            @JsonProperty(required = true, value = "name")
            @JsonPropertyDescription("A descriptive name for the screenshot file (e.g., 'homepage-after-login').")
            String name
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonClassDescription("A request to close the browser.")
    public record CloseBrowserRequest(
        // No properties needed for this request
    ) {}
}
