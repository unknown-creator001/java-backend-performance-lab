package learning.performance;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class ReportsTest {
    @Autowired Reports reports;
    @Test void optimizedPathPreservesResultsAndQueryCount(){
        var slow=reports.report("slow");
        var fast=reports.report("fast");
        assertEquals(50,fast.rows().size());
        assertEquals(slow.rows(),fast.rows());
        assertEquals(51,slow.sqlStatements());
        assertEquals(1,fast.sqlStatements());
    }
    @Test void boundedInput(){
        assertThrows(ApiException.class,()->reports.boundedWait(501));
        assertThrows(ApiException.class,()->reports.report("unknown"));
        assertEquals("completed",reports.boundedWait(1).get("status"));
    }
}
