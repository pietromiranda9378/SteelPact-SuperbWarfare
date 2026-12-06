package com.atsuishio.superbwarfare.resource.vehicle;

import com.atsuishio.superbwarfare.data.IDBasedData;
import com.atsuishio.superbwarfare.data.ObjectToList;
import com.atsuishio.superbwarfare.resource.ModelResource;
import com.google.gson.annotations.SerializedName;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DefaultVehicleResource implements IDBasedData<DefaultVehicleResource> {

    private transient String id = "";

    @Override
    public @NotNull String getId() {
        return this.id;
    }

    @Override
    public void setId(@NotNull String id) {
        this.id = id;
    }

    @SerializedName("Model")
    private ModelResource model = new ModelResource();

    public ModelResource getModel() {
        return model == null ? new ModelResource() : model;
    }

    @SerializedName("LODDistance")
    public ObjectToList<Double> lodDistance = new ObjectToList<>(48.0, 96.0);

    @SerializedName("RunningGear")
    private RunningGearResource runningGear;

    @SerializedName("AircraftRig")
    private AircraftRigResource aircraftRig;

    @SerializedName("DefensiveStationPresentation")
    private DefensiveStationResource defensiveStationPresentation;

    @SerializedName("FittedGroundRig")
    private FittedGroundRigResource fittedGroundRig;

    @SerializedName("AfterburnerPresentation")
    private AfterburnerResource afterburnerPresentation;

    @SerializedName("FlightDisplays")
    private FlightDisplaysResource flightDisplays;

    @SerializedName("CanopyGlass")
    private CanopyGlassResource canopyGlass;

    @SerializedName("CockpitGauges")
    private CockpitGaugesResource cockpitGauges;

    @SerializedName("HeadUpDisplay")
    private HeadUpDisplayResource headUpDisplay;

    @SerializedName("HeadUpDisplays")
    private HeadUpDisplayResource[] headUpDisplays;

    @SerializedName("EngineExhaust")
    private EngineExhaustResource engineExhaust;

    @SerializedName("RotaryBarrels")
    private List<RotaryBarrelResource> rotaryBarrels;

    @Nullable
    public RunningGearResource getRunningGear() {
        return runningGear;
    }

    @Nullable
    public AircraftRigResource getAircraftRig() {
        return aircraftRig;
    }

    @Nullable
    public DefensiveStationResource getDefensiveStationPresentation() {
        return defensiveStationPresentation;
    }

    @Nullable
    public FittedGroundRigResource getFittedGroundRig() {
        return fittedGroundRig;
    }

    @Nullable
    public AfterburnerResource getAfterburnerPresentation() {
        return afterburnerPresentation;
    }

    @Nullable
    public FlightDisplaysResource getFlightDisplays() {
        return flightDisplays;
    }

    @Nullable
    public CanopyGlassResource getCanopyGlass() {
        return canopyGlass;
    }

    @Nullable
    public CockpitGaugesResource getCockpitGauges() {
        return cockpitGauges;
    }

    @Nullable
    public HeadUpDisplayResource getHeadUpDisplay() {
        return headUpDisplay;
    }

    @Nullable
    public HeadUpDisplayResource[] getHeadUpDisplays() {
        return headUpDisplays;
    }

    @Nullable
    public EngineExhaustResource getEngineExhaust() {
        return engineExhaust;
    }

    @Nullable
    public List<RotaryBarrelResource> getRotaryBarrels() {
        return rotaryBarrels;
    }

    public static final class AfterburnerResource {
        @SerializedName("Schema")
        public int schema;
        @SerializedName("Frame")
        public String frame;
        @SerializedName("Outlets")
        public Outlet[] outlets;
        @SerializedName("Flame")
        public Stream flame = new Stream();
        @SerializedName("Smoke")
        public Stream smoke = new Stream();
        @SerializedName("TapEmitters")
        public TapEmitter[] tapEmitters;
        @SerializedName("Afterburning")
        public Boolean afterburning;
        @SerializedName("Palette")
        public Palette palette;
        @SerializedName("Haze")
        public Double haze;
        @SerializedName("EraTier")
        public Integer eraTier;

        public static final class Outlet {
            @SerializedName("Id")
            public String id;
            @SerializedName("Position")
            public double[] position;
            @SerializedName("Direction")
            public double[] direction;
            @SerializedName("NozzleRadiusBlocks")
            public Double nozzleRadiusBlocks;
            @SerializedName("VectorPitchDegrees")
            public Double vectorPitchDegrees;
            @SerializedName("VectorPivot")
            public double[] vectorPivot;
            @SerializedName("ExitInsetBlocks")
            public Double exitInsetBlocks;
        }

        public static final class Palette {
            @SerializedName("Core")
            public double[] core;
            @SerializedName("Flame")
            public double[] flame;
            @SerializedName("Tail")
            public double[] tail;
            @SerializedName("Diamonds")
            public double[] diamonds;
        }

        public static final class Stream {
            @SerializedName("Scale")
            public Double scale;
            @SerializedName("WidthBlocks")
            public Double widthBlocks;
            @SerializedName("LengthBlocks")
            public Double lengthBlocks;
            @SerializedName("ParticlesPerTick")
            public Double particlesPerTick;
            @SerializedName("LifetimeTicks")
            public Integer lifetimeTicks;
            @SerializedName("ColorRgb")
            public double[] colorRgb;
        }

        public static final class TapEmitter {
            @SerializedName("Outlet")
            public String outlet;
            @SerializedName("Style")
            public String style;
            @SerializedName("Interval")
            public int interval = 1;
            @SerializedName("Offset")
            public double[] offset;
            @SerializedName("Extents")
            public double[] extents;
            @SerializedName("Velocity")
            public double[] velocity;
        }
    }

    public static final class AircraftRigResource {
        @SerializedName("Schema")
        public Integer schema;
        @SerializedName("Frame")
        public String frame;
        @SerializedName("Surfaces")
        public Surface[] surfaces;
        @SerializedName("Rotors")
        public Rotor[] rotors;
        @SerializedName("Sweeps")
        public Sweep[] sweeps;
        @SerializedName("Gear")
        public Gear[] gear;
        @SerializedName("GearDoors")
        public GearDoor[] gearDoors;
        @SerializedName("Flaps")
        public Flap[] flaps;
        @SerializedName("NoseSteering")
        public NoseSteering[] noseSteering;
        @SerializedName("Actuators")
        public Actuator[] actuators;

        public static final class Actuator {
            @SerializedName("Barrel")
            public Part barrel;
            @SerializedName("Piston")
            public Part piston;
            @SerializedName("MovingBone")
            public String movingBone;
            @SerializedName("BarrelLengthPx")
            public Double barrelLengthPx;
            @SerializedName("PistonLengthPx")
            public Double pistonLengthPx;
        }

        public static final class ControlWeights {
            @SerializedName("ElevatorUp")
            public Double elevatorUp;
            @SerializedName("RightRoll")
            public Double rightRoll;
            @SerializedName("RudderRight")
            public Double rudderRight;
        }

        public static final class Flap extends Part {
            @SerializedName("Input")
            public String input;
            @SerializedName("AngleSign")
            public Integer angleSign;
            @SerializedName("MaxDeflectionDegrees")
            public Double maxDeflectionDegrees;
        }

        public static final class Gear {
            @SerializedName("Bone")
            public String bone;
            @SerializedName("Parent")
            public String parent;
            @SerializedName("VisibleWhen")
            public String visibleWhen;
            @SerializedName("Retract")
            public GearRetract retract;
        }

        public static final class GearDoor extends Part {
            @SerializedName("ClosedAngleDegrees")
            public Double closedAngleDegrees;
            @SerializedName("OpenAngleDegrees")
            public Double openAngleDegrees;
        }

        public static final class GearRetract {
            @SerializedName("Pivot")
            public double[] pivot;
            @SerializedName("Axis")
            public double[] axis;
            @SerializedName("AngleDegrees")
            public Double angleDegrees;
            @SerializedName("Slide")
            public GearSlide slide;
            @SerializedName("HideStowed")
            public Boolean hideStowed;
        }

        public static final class GearSlide {
            @SerializedName("Bone")
            public String bone;
            @SerializedName("Pivot")
            public double[] pivot;
            @SerializedName("Direction")
            public double[] direction;
            @SerializedName("DistancePx")
            public Double distancePx;
            @SerializedName("TwistDegrees")
            public Double twistDegrees;
        }

        public static final class NoseSteering extends Part {
            @SerializedName("MaxDeflectionDegrees")
            public Double maxDeflectionDegrees;
        }

        public static class Part {
            @SerializedName("Bone")
            public String bone;
            @SerializedName("Parent")
            public String parent;
            @SerializedName("Pivot")
            public double[] pivot;
            @SerializedName("Axis")
            public double[] axis;
        }

        public static final class Rotor extends Part {
            @SerializedName("SpeedChannel")
            public String speedChannel;
            @SerializedName("Direction")
            public Integer direction;
            @SerializedName("DegreesPerTickAtFullSpeed")
            public Double degreesPerTickAtFullSpeed;
        }

        public static final class Surface extends Part {
            @SerializedName("Channel")
            public String channel;
            @SerializedName("AngleSign")
            public Integer angleSign;
            @SerializedName("ControlWeights")
            public ControlWeights controlWeights;
            @SerializedName("MaxDeflectionDegrees")
            public Double maxDeflectionDegrees;
        }

        public static final class Sweep extends Part {
            @SerializedName("AngleSign")
            public Integer angleSign;
            @SerializedName("MaxDeflectionDegrees")
            public Double maxDeflectionDegrees;
            @SerializedName("Schedule")
            public SweepSchedule schedule;
        }

        public static final class SweepSchedule {
            @SerializedName("Input")
            public String input;
            @SerializedName("Interpolation")
            public String interpolation;
            @SerializedName("Points")
            public double[][] points;
        }
    }

    public static final class CanopyGlassResource {
        @SerializedName("Schema")
        public int schema;
        @SerializedName("Frame")
        public String frame;
        @SerializedName("Triangles")
        public double[] triangles;
        @SerializedName("Apex")
        public double[] apex;
        @SerializedName("Rings")
        public int rings;
        @SerializedName("Spokes")
        public double[][] spokes;
        @SerializedName("Tint")
        public int[] tint;
    }

    public static final class CockpitGaugesResource {
        @SerializedName("Schema")
        public int schema;
        @SerializedName("Frame")
        public String frame;
        @SerializedName("Gauges")
        public Gauge[] gauges;

        public static final class Gauge {
            @SerializedName("Seat")
            public int seat;
            @SerializedName("Kind")
            public String kind;
            @SerializedName("Center")
            public double[] center;
            @SerializedName("Normal")
            public double[] normal;
            @SerializedName("Up")
            public double[] up;
            @SerializedName("Diameter")
            public double diameter;
            @SerializedName("Depth")
            public double depth;
            @SerializedName("Width")
            public Double width;
            @SerializedName("Height")
            public Double height;
            @SerializedName("Columns")
            public Integer columns;
            @SerializedName("Lamps")
            public Lamp[] lamps;
        }

        public static final class Lamp {
            @SerializedName("Text")
            public String text;
            @SerializedName("Condition")
            @Nullable
            public String condition;
            @SerializedName("Colour")
            @Nullable
            public String colour;
        }
    }

    public static final class DefensiveStationResource {
        @SerializedName("Schema")
        public Integer schema;
        @SerializedName("Frame")
        public String frame;
        @SerializedName("Yaw")
        public AircraftRigResource.Part yaw;
        @SerializedName("Pitch")
        public AircraftRigResource.Part pitch;
    }

    public static final class EngineExhaustResource {
        private static final Origin[] EMPTY_ORIGINS = new Origin[0];

        @SerializedName("Schema")
        private String schema = "";
        @SerializedName("Parent")
        private String parent = "";
        @SerializedName("Origins")
        private Origin[] origins = EMPTY_ORIGINS;

        public String getSchema() {
            return schema == null ? "" : schema;
        }

        public String getParent() {
            return parent == null ? "" : parent;
        }

        public Origin[] getOrigins() {
            return origins == null ? EMPTY_ORIGINS : origins;
        }

        public static final class Origin {
            private static final double[] EMPTY_POSITION = new double[0];

            @SerializedName("Id")
            private String id = "";
            @SerializedName("Position")
            private double[] position = EMPTY_POSITION;

            public String getId() {
                return id == null ? "" : id;
            }

            public double[] getPosition() {
                return position == null ? EMPTY_POSITION : position;
            }
        }
    }

    public static final class FlightDisplaysResource {
        @SerializedName("Schema")
        public int schema;
        @SerializedName("Frame")
        public String frame;
        @SerializedName("Displays")
        public Display[] displays;
        @SerializedName("Planform")
        public double[][] planform;
        @SerializedName("Still")
        @Nullable
        public Boolean still;

        public static final class Display {
            @SerializedName("Seat")
            public int seat;
            @SerializedName("Center")
            public double[] center;
            @SerializedName("Normal")
            public double[] normal;
            @SerializedName("Up")
            public double[] up;
            @SerializedName("Width")
            public double width;
            @SerializedName("Height")
            @Nullable
            public Double height;
            @SerializedName("Depth")
            public double depth;
            @SerializedName("Kind")
            @Nullable
            public String kind;
            @SerializedName("Style")
            @Nullable
            public String style;
            @SerializedName("Theme")
            @Nullable
            public String theme;
            @SerializedName("Pages")
            @Nullable
            public String[] pages;
            @SerializedName("DefaultPage")
            @Nullable
            public String defaultPage;
            @SerializedName("Housing")
            @Nullable
            public Boolean housing;
        }
    }

    public static final class HeadUpDisplayResource {
        @SerializedName("Schema")
        public int schema;
        @SerializedName("Frame")
        public String frame;
        @SerializedName("Seat")
        public int seat;
        @SerializedName("Center")
        public double[] center;
        @SerializedName("Normal")
        public double[] normal;
        @SerializedName("Up")
        public double[] up;
        @SerializedName("Width")
        public double width;
        @SerializedName("Height")
        public double height;
        @SerializedName("Eye")
        public double[] eye;
        @SerializedName("Color")
        @Nullable
        public Integer color;
        @SerializedName("Style")
        @Nullable
        public String style;
    }

    public static final class RotaryBarrelResource {
        @SerializedName("Bone")
        public String bone;
        @SerializedName("Store")
        @Nullable
        public String store;
        @SerializedName("Channel")
        @Nullable
        public String channel;
        @SerializedName("ChannelIndex")
        @Nullable
        public Integer channelIndex;
        @SerializedName("VisibilityBone")
        @Nullable
        public String visibilityBone;
        @SerializedName("Barrels")
        public int barrels;
        @SerializedName("Rpm")
        public float rpm;
        @SerializedName("Axis")
        public double[] axis;
        @SerializedName("SpinUpTicks")
        @Nullable
        public Float spinUpTicks;
        @SerializedName("SpinDownTicks")
        @Nullable
        public Float spinDownTicks;
    }
}
