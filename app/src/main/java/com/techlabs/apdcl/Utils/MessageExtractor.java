package com.techlabs.apdcl.Utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MessageExtractor {
    public static class ExtractedInfo {
        public String fileName;
        public String workId;

        public ExtractedInfo(String fileName, String workId) {
            this.fileName = fileName;
            this.workId = workId;
        }
    }
    public static ExtractedInfo extractFileAndWorkId(String message) {
        if (message == null || message.isEmpty()) {
            return null;
        }

        Pattern pattern = Pattern.compile("'([^']+)'");
        Matcher matcher = pattern.matcher(message);

        String fileName = null;
        String workId = null;

        if (matcher.find()) {
            fileName = matcher.group(1);
        }

        if (matcher.find()) {
            workId = matcher.group(1);
        }
        if (fileName != null && workId != null) {
            return new ExtractedInfo(fileName, workId);
        }

        return null;
    }
}
