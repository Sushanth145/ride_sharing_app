package com.example.demo.model;
import java.time.Instant;
public record Rider(String id, String name, String email, String phone, Instant createdAt) implements java.io.Serializable { }
