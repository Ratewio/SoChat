package io.github.ratewio.sochat;

import org.junit.jupiter.api.Test;

import java.net.Socket;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServerTest {
    static int port = 8083;

    @Test
    void serverShouldReceiveMessageAndReturnIt() throws Exception {

        try (Server server = new Server(port);
             Socket socket = new Socket("localhost", port)) {

            //даём проинициализироваться серверу, открыться сокетам
            Thread.sleep(1000);

            //Отправляем сообщение
            Message message1 = new Message("Josh", "hello world!");
            message1.write(socket);

            //проверяем его получение и соответсвие
            Message message2 = Message.take(socket);
            assertEquals(message1, message2);
        }
    }
}