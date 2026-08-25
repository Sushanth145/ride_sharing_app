package com.example.demo.service;
import com.example.demo.dto.RiderRequest;
import com.example.demo.model.Rider;
public interface RiderService { Rider create(RiderRequest request); Rider get(String id); Rider findByEmail(String email); int count(); }
