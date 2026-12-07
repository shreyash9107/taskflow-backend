package com.taskflow.hello;

import java.time.Instant;

public record Greeting(String message, Instant timestamp) {
}
