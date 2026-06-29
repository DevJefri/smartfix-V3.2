package cl.ms_reparacion.service;

import cl.ms_reparacion.dto.RepairRequestDTO;
import cl.ms_reparacion.dto.RepairResponseDTO;
import java.util.List;

public interface RepairService {
    RepairResponseDTO createRepair(RepairRequestDTO dto);
    List<RepairResponseDTO> listByRut(String customerRut);
    List<RepairResponseDTO> listAll();
    RepairResponseDTO updateStatus(Long id, String newStatus);
}
