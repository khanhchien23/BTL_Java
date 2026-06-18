package com.medic.appointment.service;

import com.medic.appointment.dto.UserDTO;

import java.util.List;

public interface AdminUserService {
    List<UserDTO> getAllUsers();
    UserDTO createUser(UserDTO payload);
    UserDTO updateUser(String role, Long id, UserDTO payload);
    boolean deleteUser(String role, Long id);
}
