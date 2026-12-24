package com.answerscripts.transcription;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class ModelReplyJsonTest {

    @Test
    void removesACodeBlockAroundTheWholeReply() {
        String json = "{\"answers\":[]}";
        assertEquals(json, ModelReplyJson.unwrap("```json\n" + json + "\n```"));
        assertEquals(json, ModelReplyJson.unwrap("\r\n```JSON\r\n" + json + "\r\n```\r\n"));
        assertEquals(json, ModelReplyJson.unwrap("```\n" + json + "\n```"));
    }

    @Test
    void keepsPlainRepliesAndCodeBlocksInsideAnswers() {
        String json = "{\"answers\":[{\"q\":\"1\",\"text\":\"```java int x; ```\"}]}";
        assertEquals(json, ModelReplyJson.unwrap(json));
        assertEquals(json, ModelReplyJson.unwrap("```json\n" + json + "\n```"));
        assertEquals("not json", ModelReplyJson.unwrap("not json"));
        assertNull(ModelReplyJson.unwrap(null));
    }
}
