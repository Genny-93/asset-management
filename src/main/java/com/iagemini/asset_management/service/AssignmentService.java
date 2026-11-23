package com.iagemini.asset_management.service;


import com.iagemini.asset_management.repository.AssignmentRepository;
import org.springframework.stereotype.Service;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;


    public AssignmentService(AssignmentRepository assignmentRepository) {
        this.assignmentRepository = assignmentRepository;
    }


    
}
