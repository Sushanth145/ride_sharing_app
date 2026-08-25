package com.example.demo.controller;
import java.util.Map; import org.springframework.web.bind.annotation.*;
@RestController public class HealthController {@GetMapping("/api/v1/health") Map<String,String> root(){return Map.of("service","ride-sharing-platform","status","UP");}}
