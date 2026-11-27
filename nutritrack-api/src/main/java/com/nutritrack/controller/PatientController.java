package com.nutritrack.controller;

import com.nutritrack.dto.PatientDto;
import com.nutritrack.dto.PatientResponseDto;
import com.nutritrack.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin
public class PatientController {

    @Autowired
    private PatientService patientService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientResponseDto registerPatient(@Valid @RequestBody PatientDto dto,
                                              @RequestParam Long registeredBy) {
        return patientService.registerPatient(dto, registeredBy);
    }
    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<PatientResponseDto> registerMany(@Valid @RequestBody List<@Valid PatientDto> dtos,
                                             @RequestParam Long registeredBy) {
    return dtos.stream()
            .map(d -> patientService.registerPatient(d, registeredBy))
            .toList();
}
    @GetMapping
    public List<PatientResponseDto> getAllPatients(@RequestParam(required = false) Long facilityId) {
        return patientService.getAllPatients(facilityId);
    }

    @GetMapping("/{id}")
    public PatientResponseDto getPatientById(@PathVariable Long id) {
        return patientService.getPatientById(id);
    }

    @GetMapping("/status/{status}")
    public List<PatientResponseDto> getPatientsByStatus(@PathVariable String status,
                                                        @RequestParam(required = false) Long facilityId) {
        return patientService.getPatientsByStatus(status, facilityId);
    }

    @PutMapping("/{id}")
    public PatientResponseDto updatePatient(@PathVariable Long id, @Valid @RequestBody PatientDto dto) {
        return patientService.updatePatient(id, dto);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        var errors = new HashMap<String, String>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            var fieldName = ((FieldError) error).getField();
            var errorMsg = error.getDefaultMessage();
            errors.put(fieldName, errorMsg);
        });
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }
}
