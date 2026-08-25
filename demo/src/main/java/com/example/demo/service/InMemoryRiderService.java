package com.example.demo.service;
import java.time.Instant; import java.util.UUID; import java.util.concurrent.ConcurrentHashMap;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service;
import com.example.demo.dto.RiderRequest; import com.example.demo.exception.ApiException; import com.example.demo.model.Rider;
@Service public class InMemoryRiderService implements RiderService {
 private final JdbcTemplate jdbc;
 public InMemoryRiderService(JdbcTemplate jdbc) { this.jdbc=jdbc; }
 public Rider create(RiderRequest r) { required(r.name(),"name"); required(r.email(),"email"); Rider existing=findByEmail(r.email()); if(existing!=null)return existing; Rider rider=new Rider(UUID.randomUUID().toString(),r.name(),r.email(),r.phone(),Instant.now()); jdbc.update("INSERT INTO riders (id,name,email,phone,created_at) VALUES (?,?,?,?,?)",rider.id(),rider.name(),rider.email(),rider.phone(),java.sql.Timestamp.from(rider.createdAt())); return rider; }
 public Rider get(String id) { return jdbc.query("SELECT id,name,email,phone,created_at FROM riders WHERE id=?", this::map, id).stream().findFirst().orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"Rider not found: "+id)); }
 public Rider findByEmail(String email) { return jdbc.query("SELECT id,name,email,phone,created_at FROM riders WHERE lower(email)=lower(?)", this::map, email).stream().findFirst().orElse(null); }
 public int count() { return jdbc.queryForObject("SELECT COUNT(*) FROM riders", Integer.class); }
 private Rider map(java.sql.ResultSet rs,int row) throws java.sql.SQLException { return new Rider(rs.getString("id"),rs.getString("name"),rs.getString("email"),rs.getString("phone"),rs.getTimestamp("created_at").toInstant()); }
 private void required(String value,String field) { if(value==null||value.isBlank()) throw new IllegalArgumentException(field+" is required"); }
}
