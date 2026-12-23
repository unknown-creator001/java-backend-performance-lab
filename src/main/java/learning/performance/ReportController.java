package learning.performance;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
class ReportController {
    private final Reports reports;
    ReportController(Reports reports){this.reports=reports;}
    @GetMapping("/reports") Report report(@RequestParam(defaultValue="fast") String mode){return reports.report(mode);}
    @GetMapping("/bounded-wait") Map<String,Object> boundedWait(@RequestParam(defaultValue="100") int millis){return reports.boundedWait(millis);}
}
