package com.example.demo.service;
import java.time.Instant; import java.util.*; import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service;
import com.example.demo.dto.DriverRequest; import com.example.demo.exception.ApiException; import com.example.demo.model.*;
@Service public class InMemoryDriverService implements DriverService {
 private final ConcurrentHashMap<String,Driver> drivers; private final FileStateStore store;
 public InMemoryDriverService(FileStateStore store) { this.store=store; this.drivers=store.drivers(); }
 public Driver create(DriverRequest r) { req(r.name(),"name"); req(r.licenseNumber(),"licenseNumber"); Driver d=new Driver(UUID.randomUUID().toString(),r.name(),r.licenseNumber(),r.vehicleNumber(),DriverStatus.OFFLINE,null,r.rating()==null?5:r.rating(),Instant.now()); drivers.put(d.id(),d); store.save(); return d; }
 public Driver get(String id) { Driver d=drivers.get(id); if(d==null) throw new ApiException(HttpStatus.NOT_FOUND,"Driver not found: "+id); return d; }
 public Driver findByName(String name) { return drivers.values().stream().filter(d->d.name().equalsIgnoreCase(name)).findFirst().orElse(null); }
 public Driver updateStatus(String id,DriverStatus s) { if(s==null) throw new IllegalArgumentException("status is required"); Driver driver=drivers.compute(id,(key,d)->{if(d==null) throw new ApiException(HttpStatus.NOT_FOUND,"Driver not found: "+id); if(d.status()==DriverStatus.BUSY && s==DriverStatus.AVAILABLE) return d.withStatus(s); if(d.status()==DriverStatus.BUSY && s==DriverStatus.OFFLINE) throw new ApiException(HttpStatus.CONFLICT,"Busy driver cannot go offline"); return d.withStatus(s);}); store.save(); return driver; }
 public Driver updateLocation(String id,Location l) { Driver driver=drivers.compute(id,(key,d)->{if(d==null) throw new ApiException(HttpStatus.NOT_FOUND,"Driver not found: "+id); return d.withLocation(l);}); store.save(); return driver; }
 public boolean reserve(String id) { final boolean[] reserved={false}; drivers.computeIfPresent(id,(key,d)->{if(d.status()==DriverStatus.AVAILABLE){reserved[0]=true; return d.withStatus(DriverStatus.BUSY);} return d;}); if(reserved[0]) store.save(); return reserved[0]; }
 public void release(String id) { if(id!=null) { drivers.computeIfPresent(id,(key,d)->d.withStatus(DriverStatus.AVAILABLE)); store.save(); } }
 public List<Driver> nearbyAvailable(Location pickup,double radius){return drivers.values().stream().filter(d->d.status()==DriverStatus.AVAILABLE&&d.location()!=null&&d.location().distanceKmTo(pickup)<=radius).sorted(Comparator.comparingDouble(d->d.location().distanceKmTo(pickup))).toList();}
 private void req(String v,String n){if(v==null||v.isBlank())throw new IllegalArgumentException(n+" is required");}
}
