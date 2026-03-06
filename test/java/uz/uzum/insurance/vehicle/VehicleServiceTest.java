package uz.uzum.insurance.vehicle;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uz.uzum.insurance.common.ThreadLocalSingleton;
import uz.uzum.insurance.insuranceexternalprocessor.InsuranceExternalProcessorService;
import uz.uzum.insurance.insuranceexternalprocessor.VehicleSyncResponse;
import uz.uzum.insurance.jwks.User;
import uz.uzum.insurance.osagorequest.OsagoRequestService;
import uz.uzum.insurance.vehicle.dto.VehicleResponse;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepositoty vehicleRepository;

    @Mock
    private InsuranceExternalProcessorService insuranceExternalProcessorService;

    @Mock
    private OsagoRequestService osagoRequestService;

    private final VehicleMapper vehicleMapper =
            org.mapstruct.factory.Mappers.getMapper(VehicleMapper.class);

    private VehicleService vehicleService;

    @BeforeEach
    void setUp() {
        vehicleService = new VehicleService(
                vehicleRepository,
                insuranceExternalProcessorService,
                vehicleMapper,
                List.of(),
                osagoRequestService
        );
    }

    @AfterEach
    void tearDown() {
        ThreadLocalSingleton.remove();
    }

    @Test
    void should_mark_vehicle_deleted_when_provider_has_error() {

        Vehicle vehicle = Vehicle.builder()
                .model("SONG PLUS BYD")
                .techPassportSeries("AAG")
                .techPassportNumber("6827048")
                .plateNumber("01K833OC")
                .deleted(false)
                .userPinfl("51909018660010")
                .ownerPinfl("51909018660010")
                .build();

        when(vehicleRepository.findAllByUserPinflAndDeletedIsFalse("51909018660010"))
                .thenReturn(List.of(vehicle));

        when(insuranceExternalProcessorService.syncVehicles(vehicle))
                .thenReturn(new VehicleSyncResponse(
                        null,
                        null,
                        null,
                        null,
                        true,
                        0,
                        ""
                ));

        ThreadLocalSingleton.setUser(
                new User("", "51909018660010", "", null)
        );

        List<VehicleResponse> vehicleResponseList = vehicleService.syncVehicles();

        assertTrue(vehicle.isDeleted());
        assertEquals(1, vehicleResponseList.size());

        VehicleResponse vehicleResponse = vehicleResponseList.get(0);

        assertAll(
                () -> assertEquals(vehicle.getModel(), vehicleResponse.model()),
                () -> assertEquals(
                        vehicle.getTechPassportSeries() + " " + vehicle.getTechPassportNumber(),
                        vehicleResponse.techPassport()
                ),
                () -> assertEquals(vehicle.getOwnerPinfl(), vehicleResponse.ownerPinfl())
        );
    }
}
