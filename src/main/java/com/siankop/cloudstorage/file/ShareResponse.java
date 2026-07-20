package com.siankop.cloudstorage.file;

import java.time.Instant;

public record ShareResponse(String token, Instant expiresAt, String publicPath) {
}
