package com.example.crudapp.scope.prototype;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Scope("prototype")
public class ReportBuilder {

    @Autowired
    DocumentRepository documentRepository;

    private String documentId;                       // step 1 state
    private final List<String> rows = new ArrayList<>();   // step 2 state

    public void setDocumentId(String documentId) {   // step 1
        this.documentId = documentId;
    }

    public void process() {                          // step 2
        rows.addAll(documentRepository.findLines(documentId));
    }

    public List<String> send() {                     // step 3
        return rows;
    }
}

/**
 * So here the ReportBuilder instance created for each User
 * Assuming  three steps happen in one API call
 * like the save document, then get the documents to a statefull object , then send it
 */