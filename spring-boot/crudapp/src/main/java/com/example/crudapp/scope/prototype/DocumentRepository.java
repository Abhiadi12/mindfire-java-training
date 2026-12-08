package com.example.crudapp.scope.prototype;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DocumentRepository {
    public  List<String> findLines(String documentId) {
        System.out.println("ducument id " + documentId);
        return List.of("ram", "sym", "tan");
    }
}
