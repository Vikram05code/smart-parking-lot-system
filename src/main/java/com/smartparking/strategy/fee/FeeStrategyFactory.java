package com.smartparking.strategy.fee;

import com.smartparking.enums.VehicleType;
import com.smartparking.exception.SmartParkingException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves the correct {@link FeeStrategy} for a given {@link VehicleType}.
 * New strategies are auto-discovered via Spring's component scan.
 */
@Component
public class FeeStrategyFactory {

    private final Map<VehicleType, FeeStrategy> strategies = new EnumMap<>(VehicleType.class);

    public FeeStrategyFactory(List<FeeStrategy> feeStrategies) {
        feeStrategies.forEach(s -> strategies.put(s.getVehicleType(), s));
    }

    /**
     * Returns the strategy for the given vehicle type.
     *
     * @throws SmartParkingException if no strategy is registered for the type
     */
    public FeeStrategy getStrategy(VehicleType vehicleType) {
        FeeStrategy strategy = strategies.get(vehicleType);
        if (strategy == null) {
            throw new SmartParkingException(
                    "No fee strategy registered for vehicle type: " + vehicleType);
        }
        return strategy;
    }
}
