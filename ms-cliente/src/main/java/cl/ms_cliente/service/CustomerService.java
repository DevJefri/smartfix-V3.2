package cl.ms_cliente.service;

import java.util.List;

import cl.ms_cliente.dto.CustomerRequestDTO;
import cl.ms_cliente.dto.CustomerResponseDTO;

public interface CustomerService {
    CustomerResponseDTO saveCustomer(CustomerRequestDTO dto);
    CustomerResponseDTO getByRut(String rut);
    CustomerResponseDTO updateByRut(String rut, CustomerRequestDTO dto);
    void deleteByRut(String rut);
    List<CustomerResponseDTO> listCustomers();
}
