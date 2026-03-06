package uz.uzum.insurance.vehicle;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uz.uzum.insurance.insuranceexternalprocessor.InsuranceExternalProcessorService;
import uz.uzum.insurance.common.ThreadLocalSingleton;
import uz.uzum.insurance.jwks.User;
import uz.uzum.insurance.osagorequest.OsagoRequestService;
import uz.uzum.insurance.vehicle.createvehicle.VehicleCreateStrategy;
import uz.uzum.insurance.vehicle.dto.VehicleCreateRequest;
import uz.uzum.insurance.vehicle.dto.VehicleResponse;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleServiceCreateTest {

    @Mock
    private VehicleRepositoty vehicleRepository;

    @Mock
    private InsuranceExternalProcessorService insuranceExternalProcessorService;

    @Mock
    private VehicleMapper vehicleMapper;

    @Mock
    private VehicleCreateStrategy strategy1;

    @Mock
    private VehicleCreateStrategy strategy2;
    @Mock
    private OsagoRequestService osagoRequestService;

    private VehicleService vehicleService;

    @BeforeEach
    void setUp() {
        vehicleService = new VehicleService(
                vehicleRepository,
                insuranceExternalProcessorService,
                vehicleMapper,
                List.of(strategy1, strategy2),
                osagoRequestService
        );
    }

    @AfterEach
    void tearDown() {
        ThreadLocalSingleton.remove();
    }

    @Test
    void should_mark_existing_vehicle_deleted() {

        Vehicle existing = Vehicle.builder()
                .deleted(false)
                .build();

        when(vehicleRepository.findByUserPinflAndPlateNumberAndTechPassportSeriesAndTechPassportNumber(
                any(), any(), any(), any()
        )).thenReturn(Optional.of(existing));

        when(vehicleRepository.save(existing)).thenReturn(existing);
        when(vehicleMapper.toResponse(existing, null))
                .thenReturn(mock(VehicleResponse.class));

        ThreadLocalSingleton.setUser(new User("", "123", "", null));

        vehicleService.createVehicles(mock(VehicleCreateRequest.class));

        assertTrue(existing.isDeleted());
        verify(strategy1, never()).register(any(), any());
    }

    @Test
    void should_use_first_matching_strategy() {

        VehicleCreateRequest request = mock(VehicleCreateRequest.class);
        Vehicle vehicle = new Vehicle();

        when(vehicleRepository.findByUserPinflAndPlateNumberAndTechPassportSeriesAndTechPassportNumber(
                any(), any(), any(), any()
        )).thenReturn(Optional.empty());

        when(strategy1.supports(request)).thenReturn(true);
        when(strategy1.register(eq(request), any())).thenReturn(vehicle);

        when(vehicleRepository.save(vehicle)).thenReturn(vehicle);
        when(vehicleMapper.toResponse(vehicle, null))
                .thenReturn(mock(VehicleResponse.class));

        ThreadLocalSingleton.setUser(new User("", "123", "", null));

        vehicleService.createVehicles(request);

        verify(strategy1).register(eq(request), any());
        verify(strategy2, never()).register(any(), any());
    }

    @Test
    void should_use_second_strategy_if_first_not_supported() {

        VehicleCreateRequest request = mock(VehicleCreateRequest.class);
        Vehicle vehicle = new Vehicle();

        when(vehicleRepository.findByUserPinflAndPlateNumberAndTechPassportSeriesAndTechPassportNumber(
                any(), any(), any(), any()
        )).thenReturn(Optional.empty());

        when(strategy1.supports(request)).thenReturn(false);
        when(strategy2.supports(request)).thenReturn(true);
        when(strategy2.register(eq(request), any())).thenReturn(vehicle);

        when(vehicleRepository.save(vehicle)).thenReturn(vehicle);
        when(vehicleMapper.toResponse(vehicle, null))
                .thenReturn(mock(VehicleResponse.class));

        ThreadLocalSingleton.setUser(new User("", "123", "", null));

        vehicleService.createVehicles(request);

        verify(strategy1, never()).register(any(), any());
        verify(strategy2).register(eq(request), any());
    }

}
