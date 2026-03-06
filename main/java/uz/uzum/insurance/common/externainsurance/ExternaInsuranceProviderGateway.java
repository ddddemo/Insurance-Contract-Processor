package uz.uzum.insurance.common.externainsurance;

import uz.uzum.insurance.osagorequest.OsagoRequest;
import uz.uzum.insurance.vehicle.dto.CreateContractResult;
import uz.uzum.insurance.vehicle.dto.VehicleProviderData;

import java.math.BigDecimal;
import java.util.List;

public interface ExternaInsuranceProviderGateway {

    VehicleProviderData getVehicle(
            String techPassportSeries,
            String techPassportNumber,
            String plateNumber
    );

    BigDecimal calculate(
            String techPassportSeries,
            String techPassportNumber,
            String plateNumber,
            long periodId,
            boolean limited,
            List<String> drivers
    );

    CreateContractResult createContract(OsagoRequest request);
}
