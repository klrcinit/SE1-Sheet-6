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

public int getBattery() {
return battery;
}

public void setBattery(int battery) {
if (droneType != DroneType.SURVEYOR) {
throw new IllegalStateException("Only SURVEYOR uses battery");
}
this.battery = battery;
}


public int getOperationRange() {
return operationRange;
}

public void setOperationRange(int operationRange) {
if (operationMode == OperationMode.LOW_ALTITUDE) {
this.operationRange = 0; // ignored
return;
}
this.operationRange = operationRange;
}

public boolean isShieldModeEnabled() {
return shieldModeEnabled;
}

public void setShieldModeEnabled(boolean shieldModeEnabled) {
if (droneType != DroneType.GUARDIAN) {
throw new IllegalStateException("Only GUARDIAN can enable shield mode");
}
this.shieldModeEnabled = shieldModeEnabled;
}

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
if (droneType == null) {
throw new IllegalArgumentException("Drone type must not be null");
}
this.droneType = droneType;
}


public OperationMode getOperationMode() {
return operationMode;
}

public void setOperationMode(OperationMode operationMode) {
if (operationMode == null) {
throw new IllegalArgumentException("operationMode must not be null");
}
if (droneType == null) {
throw new IllegalStateException("droneType must be set before operationMode");
}

if (droneType == DroneType.SURVEYOR && operationMode != OperationMode.SCAN) {
throw new IllegalStateException("Surveyor must always be in SCAN mode");
}
if (droneType == DroneType.COURIER && operationMode == OperationMode.SCAN) {
throw new IllegalStateException("Courier cannot use SCAN mode");
}
if (droneType == DroneType.GUARDIAN && operationMode == OperationMode.LOW_ALTITUDE) {
throw new IllegalStateException("Guardian cannot use LOW_ALTITUDE mode");
}

this.operationMode = operationMode;

if (operationMode == OperationMode.LOW_ALTITUDE) {
this.operationRange = 0;
}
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
