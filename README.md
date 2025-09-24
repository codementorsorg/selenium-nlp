# Spring AI Selenium Agent

This project is a Spring Boot application that integrates Spring AI with Selenium to create a chat-based interface for browser automation. Users can type natural language commands (e.g., "Navigate to google.com and search for cats") into a web UI, and the application will interpret these commands using a Large Language Model (LLM) to drive a web browser via Selenium.

This serves as a powerful demonstration of how to use LLMs as reasoning engines to orchestrate actions with external tools.

---

## 🏛️ Architecture

The application follows a modular architecture that separates concerns, making it easy to understand and extend.

Here's a high-level overview of the data flow when a user sends a command:

```
[👤 User @ Chat UI]
       |
       v
[🌐 Spring Web Controller (`/chat`)]  (Receives HTTP request)
       |
       v
[🧠 OrchestrationService]             (Manages the conversation with the LLM)
       |
       v
[🤖 Spring AI ChatClient]             (Sends prompt and tools to the LLM)
       |
       v
[✨ LLM (e.g., OpenAI GPT)]           (Decides which tool to use, e.g., `navigateTo`)
       |
       v
[🔧 AutomationToolsConfig]            (Spring AI executes the chosen function bean)
       |
       v
[⚙️ Selenium Services]                (e.g., NavigationService, ElementService)
       |
       v
[🚗 Selenium WebDriver]               (Sends commands to the browser driver)
       |
       v
[🖥️ Web Browser (Chrome/Firefox)]     (Executes the command)
```

---

## 🚀 Setup and Running the Application

Follow these steps to get the application running on your local machine.

### Prerequisites

*   **Java 17 or later**: The project is built on Java 17.
*   **Apache Maven**: To build the project and manage dependencies.
*   **OpenAI API Key**: The application uses an OpenAI model for its reasoning capabilities. You can get an API key from [OpenAI's website](https://platform.openai.com/account/api-keys).
*   **Google Chrome or Mozilla Firefox**: The application will automate one of these browsers.

### 1. Clone the Repository

```bash
git clone <repository-url>
cd spring-ai-selenium-agent
```

### 2. Configure Your API Key

Open the `src/main/resources/application.properties` file and replace `YOUR_OPENAI_API_KEY` with your actual OpenAI API key.

```properties
# IMPORTANT: You must provide your own OpenAI API key.
spring.ai.openai.api-key=YOUR_OPENAI_API_KEY
```

### 3. Choose a Browser (Optional)

The application defaults to using Google Chrome. If you want to use Firefox, you can change the `selenium.browser` property in `application.properties`:

```properties
# The browser to use for automation. Supported values: "chrome", "firefox"
selenium.browser=firefox
```

### 4. Run the Application

You can run the application using the Spring Boot Maven plugin:

```bash
mvn spring-boot:run
```

The application will start, and the server will be running on `http://localhost:8080`.

### 5. Access the Chat UI

Open your web browser and navigate to [http://localhost:8080](http://localhost:8080). You should see the chat interface, ready to accept your commands.

---

## 💡 How It Works

The magic of this application lies in **Spring AI's function calling feature**. Here’s a step-by-step breakdown of what happens when you give it a command:

1.  **User Input**: You type a command like `Go to wikipedia.org and search for "Spring Framework"` into the chat UI.
2.  **Frontend to Backend**: The JavaScript in the UI sends this text to the `/chat` endpoint on the Spring Boot backend.
3.  **Controller to Service**: The `ChatController` receives the request and passes the message to the `OrchestrationService`.
4.  **AI Orchestration**: The `OrchestrationService` sends your message to the LLM. Crucially, it also tells the LLM about all the available "tools" (Java functions) it can use, like `navigateTo`, `typeText`, and `clickElement`. The descriptions for these functions are sent along, which is how the LLM knows what each tool does.
5.  **LLM Reasoning**: The LLM analyzes your request and determines the sequence of actions required. It decides it needs to:
    *   Call the `navigateTo` function with the URL `https://wikipedia.org`.
    *   Call the `typeText` function on the search bar with the text `Spring Framework`.
    *   Call the `clickElement` function on the search button.
6.  **Function Execution**: Spring AI receives the structured function call requests from the LLM. It automatically finds the corresponding `@Bean` in the `AutomationToolsConfig` and executes it with the arguments provided by the LLM.
7.  **Selenium in Action**: The function bean (e.g., `navigateTo`) delegates the call to the appropriate `Selenium Service` (e.g., `NavigationService`). This service uses the Selenium `WebDriver` to perform the actual browser action.
8.  **Feedback Loop**: Each tool function returns a `String` result (e.g., "Successfully navigated to wikipedia.org"). Spring AI sends this result back to the LLM. The LLM sees the successful result and proceeds to the next function call in its plan.
9.  **Final Response**: Once all actions are complete, the LLM generates a final, human-friendly summary of what it did. This summary is sent back to the UI and displayed in the chat. If a screenshot is taken, the UI receives a special message type and renders the image.

---

## 💻 Detailed Code Walkthrough

This section breaks down the key parts of the codebase for beginners.

### The Controllers (API Layer)

*   **`ChatController.java`**: This is the main entry point for chat messages.
    *   `@RestController`: Marks this class as a Spring controller where every method returns a domain object instead of a view.
    *   `@PostMapping("/chat")`: Maps HTTP POST requests to the `/chat` path to the `sendMessage` method.
    *   It takes a `ChatRequest` object (containing the user's message) and returns a `ChatResponse`. It calls the `OrchestrationService` to do the heavy lifting. It also checks if a screenshot was created and formats the response message accordingly.
*   **`ScreenshotController.java`**: This controller is dedicated to serving static image files.
    *   `@GetMapping("/screenshots/{filename:.+}")`: Maps GET requests for URLs like `/screenshots/my-image.png` to the `serveScreenshot` method.
    *   It reads the specified file from the `screenshots/` directory on the filesystem and returns it as a `Resource` with the correct `Content-Type` (`image/png`), allowing the browser to display it.

### The Spring AI Integration (The Brains)

*   **`OrchestrationService.java`**: This service is the central coordinator.
    *   It uses `ChatClient.Builder` to construct a `ChatClient`.
    *   `.defaultSystem(...)`: Sets a system prompt that gives the LLM its core instructions and personality.
    *   `.defaultFunctions(...)`: This is the most important part. It lists the names of the function beans that the LLM is allowed to call. Spring AI will find these beans in the application context.
    *   `processRequest()`: This method takes the user message and sends it to the `ChatClient`, which handles the entire conversation flow, including executing function calls.
*   **`service/tool/AutomationToolsConfig.java`**: This is where we define the tools the LLM can use.
    *   `@Configuration`: Marks this as a Spring configuration class.
    *   `@Bean` and `@Description`: Each method defines a function that the LLM can use. The `@Description` annotation is critical—it provides the text that the LLM uses to understand what the function does and what its parameters are for.
    *   **Function Beans**: Each bean is a `java.util.function.Function` that takes a request record (e.g., `NavigateToRequest`) and returns a `String`.
    *   **Request Records**: We use Java `record` classes (e.g., `NavigateToRequest`, `TypeTextRequest`) to define the expected input for each function. Spring AI automatically maps the LLM's JSON output to these records. The `@JsonPropertyDescription` provides hints to the LLM about what each field means.

### The Selenium Utilities (The Hands)

The `service` package contains several classes, each with a specific responsibility, making the code clean and testable.

*   **`BrowserService.java`**: Manages the `WebDriver` lifecycle. It uses a `ThreadLocal<WebDriver>` to ensure that each request thread gets its own browser instance, which is crucial for preventing conflicts in a web application. It uses `WebDriverManager` to automatically download and configure the correct browser driver.
*   **`NavigationService.java`**: Handles `driver.get(url)` commands.
*   **`ElementService.java`**: Handles finding elements (`findElement`) and interacting with them (`click`, `sendKeys`).
*   **`WaitService.java`**: Handles explicit waits (`WebDriverWait`) to make the automation more robust by waiting for elements to become visible before interacting with them.
*   **`AssertionService.java`**: Performs checks, like verifying if an element contains certain text.
*   **`ScreenshotService.java`**: Takes screenshots using `TakesScreenshot` and saves them to the `screenshots/` directory.

### The UI Layer (The Face)

*   **`templates/index.html`**: A standard HTML5 file using Thymeleaf (though no server-side templating is used here). It defines the structure of the chat window, message area, and input form.
*   **`static/css/style.css`**: Provides the styling for the chat UI, including colors, fonts, and the layout of chat bubbles.
*   **`static/js/chat.js`**: The client-side logic. It listens for the form submission, uses the `fetch` API to send the user's message to the backend, and then dynamically creates and appends new message bubbles to the chat window based on the server's response.

---

## ✅ Capabilities

*   **Browser Navigation**: "Go to google.com"
*   **Element Interaction**: "Click the button with class 'btn-submit'"
*   **Text Input**: "Type 'hello world' into the input with id 'search'"
*   **Explicit Waits**: "Wait for the element with selector '#results' to appear for 10 seconds"
*   **Text Assertion**: "Check if the element with id 'title' contains the text 'Welcome'"
*   **Screenshots**: "Take a screenshot and name it 'homepage'"
*   **Chained Commands**: "Navigate to wikipedia.org, search for 'Java', then take a screenshot"

## ⚠️ Limitations

*   **Single Session**: The application only manages a single browser instance at a time.
*   **Basic Error Handling**: If the LLM generates an invalid selector or an action fails, the error is reported, but the system doesn't have advanced recovery mechanisms.
*   **No Complex Logic**: The LLM can chain commands, but it cannot create loops, variables, or conditional logic within its execution plan.
*   **Stateless Conversations**: The application does not maintain a long-term memory of the conversation between restarts.

## 🚀 Future Enhancements

*   **Multi-Session Support**: Allow different users to have their own independent browser automation sessions.
*   **More Tools**: Add more Selenium functions for handling things like cookies, iFrames, browser tabs, and dropdown menus.
*   **Enhanced Selectors**: Add support for other locator strategies like XPath.
*   **Vector Database Memory**: Integrate a vector database to provide the LLM with long-term memory or examples of complex tasks.
*   **Grid Support**: Add configuration to run Selenium tests on a remote Selenium Grid.
*   **Containerization**: Package the application in a Docker container for easy deployment.

---
This project was generated by an AI agent.
