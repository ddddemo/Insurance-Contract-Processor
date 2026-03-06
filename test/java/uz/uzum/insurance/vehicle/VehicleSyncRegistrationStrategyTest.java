package uz.uzum.insurance.vehicle;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uz.uzum.insurance.exception.VehicleErrorException;
import uz.uzum.insurance.exception.VehicleNeedInfoException;
import uz.uzum.insurance.exception.VehicleNotFoundException;
import uz.uzum.insurance.insuranceexternalprocessor.InsuranceExternalProcessorService;
import uz.uzum.insurance.insuranceexternalprocessor.VehicleSyncRequest;
import uz.uzum.insurance.insuranceexternalprocessor.VehicleSyncResponse;
import uz.uzum.insurance.jwks.User;
import uz.uzum.insurance.vehicle.createvehicle.VehicleSyncCreateStrategy;
import uz.uzum.insurance.vehicle.dto.VehicleCreateRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class VehicleSyncRegistrationStrategyTest {

    @Mock
    private InsuranceExternalProcessorService insuranceService;

    @Mock
    private VehicleMapper vehicleMapper;

    private VehicleSyncCreateStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new VehicleSyncCreateStrategy(
                insuranceService,
                vehicleMapper
        );
    }

    @Test
    void should_support_when_identification_data_present() {

        VehicleCreateRequest request = mock(VehicleCreateRequest.class);

        when(request.ownerPassportSeries()).thenReturn("AA");
        when(request.techPassportNumber()).thenReturn("1234567");
        when(request.ownerPinfl()).thenReturn("ownerPinfl");
        when(request.model()).thenReturn("model");

        assertTrue(strategy.supports(request));
    }

    @Test
    void should_register_via_owner_when_pinfl_matches() {

        VehicleCreateRequest request = mock(VehicleCreateRequest.class);
        User user = mock(User.class);

        when(user.pinfl()).thenReturn("123");

        VehicleSyncResponse response = new VehicleSyncResponse(
                "123",
                null,
                "BYD",
                "SONG",
                false,
                0,
                null
        );

        when(insuranceService.syncVehicles(any(VehicleSyncRequest.class)))
                .thenReturn(response);

        Vehicle expectedVehicle = new Vehicle();

        when(vehicleMapper.toVehicleViaVehicleSyncOwner(request, user, response))
                .thenReturn(expectedVehicle);

        Vehicle result = strategy.register(request, user);

        assertEquals(expectedVehicle, result);
    }

    @Test
    void should_throw_when_error_code_not_zero() {

        VehicleCreateRequest request = mock(VehicleCreateRequest.class);
        User user = mock(User.class);

        VehicleSyncResponse response = new VehicleSyncResponse(
                null,
                null,
                null,
                null,
                false,
                5,
                null
        );

        when(insuranceService.syncVehicles(any(VehicleSyncRequest.class)))
                .thenReturn(response);

        assertThrows(VehicleNotFoundException.class,
                () -> strategy.register(request, user));
    }

    @Test
    void should_throw_when_has_error() {

        VehicleCreateRequest request = mock(VehicleCreateRequest.class);
        User user = mock(User.class);

        VehicleSyncResponse response = new VehicleSyncResponse(
                null,
                null,
                null,
                null,
                true,
                0,
                "Some error"
        );

        when(insuranceService.syncVehicles(any(VehicleSyncRequest.class)))
                .thenReturn(response);

        assertThrows(VehicleErrorException.class,
                () -> strategy.register(request, user));
    }

    @Test
    void should_throw_when_pinfl_not_matches() {

        VehicleCreateRequest request = mock(VehicleCreateRequest.class);
        User user = mock(User.class);

        when(user.pinfl()).thenReturn("123");

        VehicleSyncResponse response = new VehicleSyncResponse(
                "999",
                null,
                null,
                null,
                false,
                0,
                null
        );

        when(insuranceService.syncVehicles(any(VehicleSyncRequest.class)))
                .thenReturn(response);

        assertThrows(VehicleNeedInfoException.class,
                () -> strategy.register(request, user));
    }


}
