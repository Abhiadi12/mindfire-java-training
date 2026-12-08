package com.example.crudapp.scope;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("singleton")
// A bean is only injected once it's fully ready, meaning its constructor and its @PostConstruct have both finished. So Spring builds depth-first:
public class User {
    public User() { System.out.println("User initialization"); }

    @PostConstruct
    public void init() { System.out.println("User object hashCode: " + this.hashCode()); }
}
