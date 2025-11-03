package com.udacity.jdnd.course3.critter.service;

import com.udacity.jdnd.course3.critter.entity.CustomerEntity;
import com.udacity.jdnd.course3.critter.entity.EmployeeEntity;
import com.udacity.jdnd.course3.critter.entity.PetEntity;
import com.udacity.jdnd.course3.critter.entity.ScheduleEntity;
import com.udacity.jdnd.course3.critter.repository.CustomerRepository;
import com.udacity.jdnd.course3.critter.repository.EmployeeRepository;
import com.udacity.jdnd.course3.critter.repository.PetRepository;
import com.udacity.jdnd.course3.critter.repository.ScheduleRepository;
import com.udacity.jdnd.course3.critter.schedule.ScheduleDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScheduleService {
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final PetRepository petRepository;
    private final ScheduleRepository scheduleRepository;

    public ScheduleService(CustomerRepository customerRepository, EmployeeRepository employeeRepository, PetRepository petRepository, ScheduleRepository scheduleRepository) {
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.petRepository = petRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public ScheduleDTO createSchedule(ScheduleDTO scheduleDTO) {
        ScheduleEntity schedule = new ScheduleEntity();
        schedule.setDate(scheduleDTO.getDate());
        schedule.setActivities(scheduleDTO.getActivities());

        List<EmployeeEntity> employess = scheduleDTO.getEmployeeIds().stream()
                .map(id -> employeeRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Employee not found: " + id)))
                .toList();

        List<PetEntity> pets = scheduleDTO.getPetIds().stream()
                .map(id -> petRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Employess not found: " + id)))
                .toList();

        schedule.setEmployees(employess);
        schedule.setPets(pets);

        ScheduleEntity saved = scheduleRepository.save(schedule);
        return convertToDTO(saved);
    }

    public List<ScheduleDTO> getAllSchedules() {
        return scheduleRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<ScheduleDTO> getScheduleForPet(long petId) {
        return scheduleRepository.getSchedulesByPetsId(petId).stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<ScheduleDTO> getScheduleForEmployee(long employeeId) {
        return scheduleRepository.getSchedulesByEmployeesId(employeeId).stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<ScheduleDTO> getScheduleForCustomer(long customerId) {
        CustomerEntity customerEntity = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + customerId));

        return customerEntity.getPets().stream()
                .flatMap(pet -> scheduleRepository.getSchedulesByPetsId(pet.getId()).stream())
                .distinct()
                .map(this::convertToDTO)
                .toList();
    }

    private ScheduleDTO convertToDTO(ScheduleEntity schedule) {
        ScheduleDTO dto = new ScheduleDTO();
        dto.setId(schedule.getId());
        dto.setDate(schedule.getDate());
        dto.setActivities(schedule.getActivities());
        dto.setEmployeeIds(schedule.getEmployees()
                .stream().map(EmployeeEntity::getId).toList());
        dto.setPetIds(schedule.getPets()
                .stream().map(PetEntity::getId).toList());
        return dto;
    }
}
