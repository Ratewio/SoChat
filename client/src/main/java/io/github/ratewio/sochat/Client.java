package io.github.ratewio.sochat;

import io.github.ratewio.sochat.util.LoggerFactory;

import java.io.IOException;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Client implements AutoCloseable {
    private final Logger logger = LoggerFactory.builder()
            .name(this.getClass())
            .file("File.log")
            .level(Level.ALL)
            .prettyFormatter()
            .create();

    private Socket socket;
    private String username;

    private Thread processing;

    public Client(String host, int port, String username) {
        this.username = username;
        if (username == null) {
            throw new RuntimeException("client name cannot be null");
        }

        try {
            socket = new Socket(host, port);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // поток ждёт новых сообщений от сервера
        processing = new Thread(() -> {
            while (!Thread.interrupted()) {
                // читаем по порядку все сообщения на сокете
                for (Message message; (message = Message.poll(socket)) != null; ) {
                    processMessage(message);
                }
            }
        });
        processing.start();
    }

    public void say(String text) {
        new Message(username, text).write(socket);
    }

    void processMessage(Message message) {
        logger.info(message.toPrettyString());
    }

    @Override
    public void close() {
        logger.info("Shutting down client");
        try {
            socket.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
