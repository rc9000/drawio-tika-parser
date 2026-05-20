package com.netnea.tika.drawio;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.apache.tika.detect.Detector;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.mime.MediaType;

public class DrawioDetector implements Detector {
    private static final long serialVersionUID = 1L;
    private static final int LOOKAHEAD = 8192;

    @Override
    public MediaType detect(InputStream input, Metadata metadata) throws IOException {
        String resourceName = metadata.get(TikaCoreProperties.RESOURCE_NAME_KEY);
        if (resourceName != null) {
            String lowerName = resourceName.toLowerCase();
            if (lowerName.endsWith(".drawio") || lowerName.endsWith(".diagrams")) {
                return DrawioValueParser.DRAWIO;
            }
        }

        if (input == null || !input.markSupported()) {
            return MediaType.OCTET_STREAM;
        }

        input.mark(LOOKAHEAD);
        byte[] buffer = input.readNBytes(LOOKAHEAD);
        input.reset();

        String prefix = new String(buffer, StandardCharsets.UTF_8);
        if (prefix.contains("<mxfile") || prefix.contains("<mxGraphModel")) {
            return DrawioValueParser.DRAWIO;
        }
        return MediaType.OCTET_STREAM;
    }
}
