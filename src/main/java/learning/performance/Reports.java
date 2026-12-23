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
        // The database performs a join + aggregation in ONE statement; the response has equivalent data.
        var rows=jdbc.query("""
            select c.id,c.name,coalesce(sum(p.amount),0) as total
            from (select id,name from customer order by id limit 50) c
            left join purchase p on p.customer_id=c.id
            group by c.id,c.name order by c.id
            """,(rs,n)->new CustomerTotal(rs.getInt(1),rs.getString(2),rs.getBigDecimal(3)));
        return new Report("fast",1,rows);
    }

    Map<String,Object> boundedWait(int millis){
        if(millis<0||millis>500)throw ApiException.bad("millis must be 0..500");
        if(!permits.tryAcquire()){
            metrics.counter("lab.wait.rejected").increment();
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,"Experiment concurrency limit reached");
        }
        try {
            // Simulate blocking I/O while holding a finite connection-pool resource.
            jdbc.query("select pg_sleep(?)",rs->{},millis/1000.0);
            return Map.of("waitMillis",millis,"status","completed");
        }finally{permits.release();}
    }
}
