package cl.bff_web.service;

import cl.bff_web.client.CustomerClient;
import cl.bff_web.client.RepairClient;
import cl.bff_web.dto.*;
import cl.bff_web.exception.MicroserviceUnavailableException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

@Service
public class BffServiceImpl implements BffService {

    private final CustomerClient customerClient;
    private final RepairClient repairClient;

    public BffServiceImpl(CustomerClient customerClient, RepairClient repairClient) {
        this.customerClient = customerClient;
        this.repairClient = repairClient;
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO dto) {
        try {
            return customerClient.login(dto);
        } catch (ResourceAccessException e) {
            throw new MicroserviceUnavailableException("ms-cliente");
        }
    }

    @Override
    public LoginResponseDTO register(LoginRequestDTO dto) {
        try {
            return customerClient.register(dto);
        } catch (ResourceAccessException e) {
            throw new MicroserviceUnavailableException("ms-cliente");
        }
    }

    @Override
    public DashboardResponseDTO getDashboard(String rut, String token) {
        try {
            var customer = customerClient.getByRut(rut, token);
            var repairs = repairClient.listByRut(rut, token);
            return new DashboardResponseDTO(customer, repairs);
        } catch (ResourceAccessException e) {
            throw new MicroserviceUnavailableException("microservice");
        }
    }
}
