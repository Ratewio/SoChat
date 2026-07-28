package io.github.ratewio.sochat;

import org.apache.commons.io.input.CloseShieldInputStream;
import org.apache.commons.io.output.CloseShieldOutputStream;
import tools.jackson.databind.ObjectMapper;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public record Message(long time, String nickname, String text) {
    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;
    private static final ObjectMapper mapper;

    static {
        mapper = new ObjectMapper();
    }

    public Message(String nickname, String text) {
        this(System.currentTimeMillis(), nickname, text);
    }

    public String toJSON() {
        return mapper.writeValueAsString(this);
    }

    public static Message fromJSON(String json) {
        return mapper.readValue(json, Message.class);
    }

    public byte[] toBytes() {
        String messageJson = this.toJSON();
        return messageJson.getBytes(DEFAULT_CHARSET);
    }

    public static Message fromBytes(byte[] messageBytes) {
        String messageJson = new String(messageBytes, DEFAULT_CHARSET);
        return Message.fromJSON(messageJson);
    }

    public static Message take(Socket socket) {
        try (DataInputStream in = new DataInputStream(CloseShieldInputStream.wrap(socket.getInputStream()))) {
            return read(in);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Message poll(Socket socket) {
        try (DataInputStream in = new DataInputStream(CloseShieldInputStream.wrap(socket.getInputStream()))) {
            return in.available() == 0 ? null : read(in);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Message read(DataInputStream in) throws IOException {
        // Length-Prefix Framing
        // сначала читаем длинну сообщения первым integer-ом,
        // чтобы понимать где заканчивается json
        int messageLength = in.readInt();
        byte[] messageBytes = new byte[messageLength];
        in.readFully(messageBytes);

        return fromBytes(messageBytes);
    }

    public boolean write(Socket socket) {
        byte[] messageBytes = toBytes();

        try (DataOutputStream out = new DataOutputStream(CloseShieldOutputStream.wrap(socket.getOutputStream()))) {
            // Length-Prefix Framing
            // сначала отправляем длинну сообщения первым integer-ом,
            // чтобы понимать где заканчивается json
            out.writeInt(messageBytes.length);

            // пишем само сообщение
            out.write(messageBytes);

            // завершаем запись
            out.flush();
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    public String toPrettyString() {
        return String.format("user [%s] says:\t %s", nickname, text);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Message message)) return false;
        return time == message.time && Objects.equals(text, message.text) && Objects.equals(nickname, message.nickname);
    }

    @Override
    public int hashCode() {
        return Objects.hash(time, nickname, text);
    }
}
