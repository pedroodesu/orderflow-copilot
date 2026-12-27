package io.github.pedroodesu.copilot.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AgentApplication {

    public static void main(String[] args) {
        // Client libraries may leave threads running, so end the process explicitly
        System.exit(SpringApplication.exit(SpringApplication.run(AgentApplication.class, args)));
    }
}
