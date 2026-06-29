package cl.bff_web.service;

import cl.bff_web.dto.DashboardResponseDTO;
import cl.bff_web.dto.LoginRequestDTO;
import cl.bff_web.dto.LoginResponseDTO;

public interface BffService {
    LoginResponseDTO login(LoginRequestDTO dto);
    LoginResponseDTO register(LoginRequestDTO dto);
    DashboardResponseDTO getDashboard(String rut, String token);
}
