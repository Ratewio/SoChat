package io.github.ratewio.sochat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {
    @ParameterizedTest
    @CsvSource({
            "1, 'Josh', 'Hello'",
            "2, 'Alice', 'World'",
            "3, 'Bob', 'Test message'"
    })
    void testJsonSerializeDeserialize(long time, String username, String text) {
        Message message1 = new Message(time, username, text);
        String json = message1.toJSON();
        Message message2 = Message.fromJSON(json);

        assertEquals(message1, message2);
    }
}