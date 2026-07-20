package com.siankop.cloudstorage.file;

public record DownloadPayload(byte[] bytes, String fileName, String contentType) {
}
