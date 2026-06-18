package com.medic.appointment.service;

import java.util.Map;

public interface AuthService {
    Map<String, Object> login(Map<String, String> payload);
    Map<String, Object> register(Map<String, String> payload);
}
