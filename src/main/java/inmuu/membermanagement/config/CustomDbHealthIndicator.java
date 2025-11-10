package inmuu.membermanagement.config;


import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

@Component
public class CustomDbHealthIndicator implements HealthIndicator {

    private final DataSource ds;
    public CustomDbHealthIndicator(DataSource ds) { this.ds = ds; }

    @Override
    public Health health() {
        try(Connection conn = ds.getConnection()) {

            if(conn.isValid(500)){
                return Health.up().withDetail("db", "OK").build();
            } else{

                return Health.down().withDetail("db", "Not valid").build();
            }
        }catch (Exception e){
            return Health.down(e).build();
        }
    }

}
