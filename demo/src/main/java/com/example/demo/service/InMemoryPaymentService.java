package com.example.demo.service;
import java.math.BigDecimal; import java.time.Instant; import java.util.UUID; import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import com.example.demo.exception.ApiException; import com.example.demo.model.*;
@Service public class InMemoryPaymentService implements PaymentService { private final ConcurrentHashMap<String,Payment> payments; private final FileStateStore store;
 public InMemoryPaymentService(FileStateStore store) { this.store=store; this.payments=store.payments(); }
 public Payment collect(String rideId,BigDecimal amount){Payment payment=payments.computeIfAbsent(rideId,id->new Payment(UUID.randomUUID().toString(),id,amount,PaymentStatus.SUCCESSFUL,Instant.now()));store.save();return payment;}
 public Payment getByRide(String rideId){Payment p=payments.get(rideId);if(p==null)throw new ApiException(HttpStatus.NOT_FOUND,"Payment not found for ride: "+rideId);return p;}
}
