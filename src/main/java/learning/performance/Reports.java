package learning.performance;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.Semaphore;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import io.micrometer.core.instrument.*;
import org.springframework.http.HttpStatus;

record CustomerTotal(int id,String name,BigDecimal total){}
record Report(String mode,int sqlStatements,List<CustomerTotal> rows){}

@Service
class Reports {
    private final JdbcTemplate jdbc;
    private final MeterRegistry metrics;
    // A semaphore limits concurrent slow operations. Rejected requests do not queue indefinitely.
    private final Semaphore permits=new Semaphore(4);
    Reports(JdbcTemplate jdbc,MeterRegistry metrics){this.jdbc=jdbc;this.metrics=metrics;}

    Report report(String mode){
        if(!Set.of("slow","fast").contains(mode))throw ApiException.bad("mode must be slow or fast");
        io.micrometer.core.instrument.Timer.Sample sample=io.micrometer.core.instrument.Timer.start(metrics);
        try {return mode.equals("slow")?slow():fast();}
        finally {sample.stop(metrics.timer("lab.report.duration","mode",mode));}
    }

    Report slow(){
        // N+1: one customer query, then one aggregate query for every customer.
        var customers=jdbc.query("select id,name from customer order by id limit 50",
            (rs,n)->new CustomerTotal(rs.getInt(1),rs.getString(2),BigDecimal.ZERO));
        List<CustomerTotal> result=new ArrayList<>();
        for(var c:customers){
            BigDecimal total=jdbc.queryForObject("select coalesce(sum(amount),0) from purchase where customer_id=?",BigDecimal.class,c.id());
            result.add(new CustomerTotal(c.id(),c.name(),total));
        }
        return new Report("slow",1+customers.size(),result);
    }
    Report fast(){
        // TODO: Replace 51 queries with a single aggregate join that preserves the result.
        throw new UnsupportedOperationException("TODO implementation");
    }

    Map<String,Object> boundedWait(int millis){
        // TODO: Use the semaphore to bound concurrent operations and return 429 on rejection; always release acquired permits.
        throw new UnsupportedOperationException("TODO implementation");
    }
}
