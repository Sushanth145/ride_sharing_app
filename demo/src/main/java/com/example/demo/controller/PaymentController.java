package com.example.demo.controller;
import org.springframework.web.bind.annotation.*; import com.example.demo.model.Payment; import com.example.demo.service.PaymentService;
@RestController @RequestMapping("/api/v1/payments") public class PaymentController {private final PaymentService s;public PaymentController(PaymentService s){this.s=s;}@GetMapping("/ride/{rideId}")public Payment byRide(@PathVariable String rideId){return s.getByRide(rideId);}}
