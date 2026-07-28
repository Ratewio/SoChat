package io.github.ratewio.sochat;

import io.github.ratewio.sochat.util.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.io.File;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Client implements AutoCloseable {
    private final Logger logger = LoggerFactory.builder()
            .name(this.getClass())
            .file("File.log")
            .level(Level.ALL)
            .prettyFormatter()
            .create();

    String address;
    int port;

    private Socket socket;
    private String username;

    private Thread processing;

    public void start() {
        try {
            socket = new Socket(address, port);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter username: ");
        username = sc.nextLine();
        new Thread(() -> {
            for (String message; !"/exit".equals(message = sc.nextLine()); ) {
                say(message);
            }
            close();
        }).start();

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


    public Client() {
        this(new File("settings-client.yml"));
    }

    public Client(File file) {
        YAMLMapper mapper = new YAMLMapper();
        JsonNode root = mapper.readTree(file);

        address = root.path("connect").path("address").asString();
        port = root.path("connect").path("port").asInt();
    }

    public Client(String address, int port) {
        this.address = address;
        this.port = port;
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
            processing.interrupt();
            socket.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
