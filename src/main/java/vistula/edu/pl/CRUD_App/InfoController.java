package vistula.edu.pl.CRUD_App;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InfoController {

    @Value("${app.student-id}")
    private String studentId;

    @Value("${app.name}")
    private String applicationName;

    @Value("${app.version}")
    private String version;

    @GetMapping("/api/info")
    public Map<String, String> info() {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("studentId", studentId);
        body.put("applicationName", applicationName);
        body.put("version", version);
        return body;
    }
}
