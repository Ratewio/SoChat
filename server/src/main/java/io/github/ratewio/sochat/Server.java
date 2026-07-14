package io.github.ratewio.sochat;


import io.github.ratewio.sochat.util.LoggerFactory;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Server implements AutoCloseable {
    private final Logger logger = LoggerFactory.builder()
            .name(this.getClass())
            .file("File.log")
            .level(Level.ALL)
            .prettyFormatter()
            .create();

    private List<Socket> socketList = new ObjectArrayList<>();
    private ServerSocket serverSocket;
    private Thread accepting;
    private Thread processing;

    public Server(int port) {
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
                socketList.add(socket);
                logger.info("connected new " + socket);
            }
        });
        accepting.start();

        // поток обходит все текущие подключения
        // проверяет по очереди есть ли сообщение
        processing = new Thread(() -> {
            while (!Thread.interrupted()) {
                for (Socket socket : socketList) {
                    // читаем по порядку все сообщения на сокете
                    for (Message message; (message = Message.poll(socket)) != null; ) {
                        processMessage(message);
                    }
                }
            }
        });
        processing.start();

        logger.info("started on " + serverSocket);
    }

    void processMessage(Message message) {
        logger.info(message.toPrettyString());
        notify(message);
    }

    // Отправляем сообщения всем пользователям
    public void notify(Message message) {
        int count = 0;
        for (Socket socket : socketList) {
            message.write(socket);
            ++count;
        }
        logger.info(String.format("sent message to %d users", count));
    }

    @Override
    public void close() throws Exception {
        logger.info("Shutting down server");
        accepting.interrupt();
        processing.interrupt();
        serverSocket.close();
    }

}
