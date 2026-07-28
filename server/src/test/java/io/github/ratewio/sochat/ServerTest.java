package io.github.ratewio.sochat;

import org.junit.jupiter.api.Test;

import java.net.Socket;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServerTest {
    static int port = 8083;

    @Test
    void serverShouldReceiveMessageAndReturnIt() throws Exception {
        Server server = new Server(port);
        //даём проинициализироваться серверу, открыться сокетам
        server.start();
        Thread.sleep(1000);
        try (Socket socket = new Socket("localhost", port)) {

            //Отправляем сообщение
            Message message1 = new Message("Josh", "hello world!");
            message1.write(socket);

            //проверяем его получение и соответсвие
            Message message2 = Message.take(socket);
            assertEquals(message1, message2);
        }
    }
}