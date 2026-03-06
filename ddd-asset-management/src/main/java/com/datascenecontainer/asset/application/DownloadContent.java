package com.datascenecontainer.asset.application;

import java.io.InputStream;

public class DownloadContent {
    private final String fileName;
    private final InputStream stream;

    public DownloadContent(String fileName, InputStream stream) {
        this.fileName = fileName;
        this.stream = stream;
    }

    public String getFileName() {
        return fileName;
    }

    public InputStream getStream() {
        return stream;
    }
}
