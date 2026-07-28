package io.github.ratewio.sochat;


import io.github.ratewio.sochat.util.LoggerFactory;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import tools.jackson.databind.JsonNode;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Server implements AutoCloseable {
    private final Logger logger = LoggerFactory.builder()
            .name(this.getClass())
            .file("File.log")
            .level(Level.ALL)
            .prettyFormatter()
            .create();

    private volatile List<Socket> socketList = new ObjectArrayList<>();
    private ServerSocket serverSocket;
    private Thread accepting;
    private Thread processing;
    private int port;

    public void start() {
        new Thread(() -> {
            Scanner scanner = new Scanner(System.in);
            for (String input; !"/stop".equals(input = scanner.nextLine()); ) ;
            close();
        }).start();

        try {
            serverSocket = new ServerSocket(port);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //Поток постоянно ждёт нового подключения и принимает его
        accepting = new Thread(() -> {
            while (!Thread.interrupted()) {
                Socket socket;
                try {
                    socket = serverSocket.accept();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                synchronized (socketList) {
                    socketList.add(socket);
                }
                logger.info("connected new " + socket);
            }
        });
        accepting.start();

        // поток обходит все текущие подключения
        // проверяет по очереди есть ли сообщение
        processing = new Thread(() -> {
            while (!Thread.interrupted()) {
                synchronized (socketList) {
                    for (Socket socket : socketList) {
                        // читаем по порядку все сообщения на сокете
                        for (Message message; (message = Message.poll(socket)) != null; ) {
                            processMessage(message);
                        }
                    }
                }
            }
        });
        processing.start();

        logger.info("started on " + serverSocket);
    }


    public Server() {
        this(new File("settings-server.yml"));
    }

    public Server(File file) {
        YAMLMapper mapper = new YAMLMapper();
        JsonNode root = mapper.readTree(file);

        port = root.path("host").path("port").asInt();
    }

    public Server(int port) {
        this.port = port;
    }

    void processMessage(Message message) {
        logger.info(message.toPrettyString());
        notify(message);
    }

    // Отправляем сообщения всем пользователям
    public void notify(Message message) {
        int count = 0;
        synchronized (socketList) {
            for (Iterator<Socket> iterator = socketList.iterator(); iterator.hasNext();) {
                Socket socket = iterator.next();
                if (message.write(socket)) {
                    ++count;
                } else {
                    iterator.remove();
                }
            }
            logger.info(String.format("sent message to %d users", count));
        }
    }

    @Override
    public void close() {
        logger.info("Shutting down server");
        try {
            accepting.interrupt();
            processing.interrupt();
            serverSocket.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
