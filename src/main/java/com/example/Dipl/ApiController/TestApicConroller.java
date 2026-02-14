package com.example.Dipl.ApiController;

import com.example.Dipl.model.Roles;
import com.example.Dipl.repository.RolesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;

import java.sql.Struct;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class TestApicConroller {
    private final RolesRepository rolesRepository;
    private final ObjectMapper objectMapper;

    @GetMapping("/api/test")
    public String getRoles() {
        List<Roles> roles = rolesRepository.findAll();
        return objectMapper.writeValueAsString(roles);
    }
    @PostMapping("/api/add")
    public void addRoles(@RequestBody Roles roles) {
        rolesRepository.save(roles);
    }
    @DeleteMapping("/api/{id}")
    public void deleteRoles(@PathVariable Integer id) {
        rolesRepository.deleteById(id);
    }

}
