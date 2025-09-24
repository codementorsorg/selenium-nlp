document.addEventListener('DOMContentLoaded', () => {
    const chatForm = document.getElementById('chat-form');
    const messageInput = document.getElementById('message-input');
    const chatMessages = document.getElementById('chat-messages');
    const loadingIndicator = document.getElementById('loading-indicator');

    chatForm.addEventListener('submit', async (e) => {
        e.preventDefault();

        const message = messageInput.value.trim();
        if (!message) {
            return;
        }

        // Add user message to chat
        addMessage(message, 'user');
        messageInput.value = '';

        // Show loading indicator
        loadingIndicator.style.display = 'flex';

        try {
            // Send message to backend
            const response = await fetch('/chat', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ message: message }),
            });

            if (!response.ok) {
                throw new Error(`HTTP error! Status: ${response.status}`);
            }

            const data = await response.json();

            // Add bot responses to chat
            data.messages.forEach(msg => {
                addMessage(msg.content, 'bot', msg.type);
            });

        } catch (error) {
            console.error('Error:', error);
            addMessage(`Sorry, something went wrong: ${error.message}`, 'bot', 'error');
        } finally {
            // Hide loading indicator
            loadingIndicator.style.display = 'none';
        }
    });

    function addMessage(content, sender, type = 'text') {
        const messageElement = document.createElement('div');
        messageElement.classList.add('message', sender);

        if (type === 'screenshot') {
            const img = document.createElement('img');
            img.src = content;
            img.alt = 'Screenshot';
            img.classList.add('screenshot');
            // Optional: open in new tab on click
            img.onclick = () => window.open(content, '_blank');

            const textElement = document.createElement('p');
            textElement.textContent = "A screenshot was taken:";
            messageElement.appendChild(textElement);
            messageElement.appendChild(img);

        } else {
            const p = document.createElement('p');
            p.textContent = content;
            messageElement.appendChild(p);
        }

        chatMessages.appendChild(messageElement);
        scrollToBottom();
    }

    function scrollToBottom() {
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }
});
