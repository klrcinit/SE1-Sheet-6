package at.aau.serg.exercises.dronelogic;

public class Drone {

public enum DroneType {
SURVEYOR,
GUARDIAN,
COURIER
}

public enum OperationMode {
LOW_ALTITUDE, HIGH_ALTITUDE, SCAN
}

public enum PayloadEffect {
NONE, THERMAL, CAMERA, JAMMER, MEDICAL
}

    private String serialNumber;

    private Integer firmwareVersion;

    /**
     * Allowed types: Surveyor, Guardian, Courier
     */

private DroneType droneType;

    private double payload;

    /**
     * Used for scan and high-altitude modes, low-altitude ignores this value
     */
    private int operationRange;

    /**
     * 1 := lowAltitude (guardian always has this disabled)
     * 2 := highAltitude
     * 3 := scan (only surveyor has this, always)
     */

private OperationMode operationMode;

    /**
     * None (null), thermal, camera, jammer, medical
     */

private PayloadEffect payloadEffect;


    /**
     * Indicates if a guardian currently has their shield mode enabled
     */
    private boolean shieldModeEnabled;

    /**
     * Available battery of surveyor
     */
    private int battery;

public String getSerialNumber() {
return serialNumber;
}

public void setSerialNumber(String serialNumber) {
this.serialNumber = serialNumber;
}

public Integer getFirmwareVersion() {
return firmwareVersion;
}

public PayloadEffect getPayloadEffect() {
return payloadEffect;
}

public void setPayloadEffect(PayloadEffect payloadEffect) {
this.payloadEffect = payloadEffect;
}

public void setFirmwareVersion(Integer firmwareVersion) {
this.firmwareVersion = firmwareVersion;
}

public DroneType getDroneType() {
return droneType;
}

public void setDroneType(DroneType droneType) {
this.droneType = droneType;
}

public OperationMode getOperationMode() {
return operationMode;
}

public void setOperationMode(OperationMode operationMode) {
this.operationMode = operationMode;
}


public String getDescription() {
if (droneType == null) {
throw new IllegalStateException("Drone type must not be null");
}

switch (droneType) {
case SURVEYOR:
return "Surveyor: A drone specialized in scanning and mapping areas.";
case GUARDIAN:
return "Guardian: A drone designed to patrol and protect zones.";
case COURIER:
return "Courier: A drone optimized for fast package delivery.";
default:
throw new IllegalStateException("Unexpected drone type: " + droneType);
}
        }

    public boolean isCertified() {
return firmwareVersion != null && firmwareVersion == 12;
    }
}
