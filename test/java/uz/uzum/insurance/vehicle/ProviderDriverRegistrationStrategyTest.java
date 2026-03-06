package uz.uzum.insurance.vehicle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uz.uzum.insurance.exception.OwnerErrorException;
import uz.uzum.insurance.exception.OwnerNotFoundException;
import uz.uzum.insurance.insuranceexternalprocessor.InsuranceExternalProcessorService;
import uz.uzum.insurance.insuranceexternalprocessor.ProviderPersonResponse;
import uz.uzum.insurance.jwks.User;
import uz.uzum.insurance.vehicle.createvehicle.ProviderPersonVehicleCreateStrategy;
import uz.uzum.insurance.vehicle.dto.VehicleCreateRequest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProviderDriverRegistrationStrategyTest {

    @Mock
    private InsuranceExternalProcessorService insuranceService;

    @Mock
    private VehicleMapper vehicleMapper;

    @Mock
    private VehicleCreateRequest request;

    @Mock
    private User user;

    private ProviderPersonVehicleCreateStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new ProviderPersonVehicleCreateStrategy(
                insuranceService,
                vehicleMapper
        );
    }

    @Test
    void should_register_vehicle_when_provider_returns_success() {

        when(request.ownerBirthDate()).thenReturn(LocalDate.now());
        when(request.ownerPassportNumber()).thenReturn("1234567");
        when(request.ownerPassportSeries()).thenReturn("AA");

        ProviderPersonResponse response =
                new ProviderPersonResponse(
                        "99999999999999",
                        false,
                        0,
                        null
                );

        when(insuranceService.getProviderPerson(any(),
                any(),
                any()))
                .thenReturn(response);

        Vehicle expectedVehicle = new Vehicle();

        when(vehicleMapper.toVehicleViaProviderDriver(
                request,
                user,
                "99999999999999"
        )).thenReturn(expectedVehicle);

        Vehicle result = strategy.register(request, user);

        assertEquals(expectedVehicle, result);

        verify(vehicleMapper).toVehicleViaProviderDriver(
                request,
                user,
                "99999999999999"
        );
    }

    @Test
    void should_throw_owner_error_when_error_code_not_zero() {

        ProviderPersonResponse response =
                new ProviderPersonResponse(
                        null,
                        false,
                        5,
                        null
                );

        when(insuranceService.getProviderPerson(any(),
                any(),
                any()))
                .thenReturn(response);

        assertThrows(OwnerErrorException.class,
                () -> strategy.register(request, user));
    }

    @Test
    void should_throw_owner_not_found_when_has_error_true() {

        ProviderPersonResponse response =
                new ProviderPersonResponse(
                        null,
                        true,
                        0,
                        "Owner not found"
                );

        when(insuranceService.getProviderPerson(any(),
                any(),
                any()))
                .thenReturn(response);

        assertThrows(OwnerNotFoundException.class,
                () -> strategy.register(request, user));
    }
}
