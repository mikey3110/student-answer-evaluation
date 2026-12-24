package com.answerscripts.transcription;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Models sometimes wrap the JSON they were asked for in a Markdown code block. */
public final class ModelReplyJson {

    private static final Pattern CODE_BLOCK = Pattern.compile(
            "\\s*```(?:json)?\\s*(.*?)\\s*```\\s*", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);

    private ModelReplyJson() {}

    /** Returns the contents of the code block when it is the whole reply; otherwise returns the reply unchanged. */
    public static String unwrap(String reply) {
        if (reply == null) return null;
        Matcher matcher = CODE_BLOCK.matcher(reply);
        return matcher.matches() ? matcher.group(1) : reply;
    }
}
