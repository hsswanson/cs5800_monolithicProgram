package imageEditor.formula;

public class CoordinateRange {

    private final String coordinateName;
    private final RangeBoundary lowerBoundary;
    private final RangeBoundary upperBoundary;

    public CoordinateRange(
            String coordinateName,
            RangeBoundary lowerBoundary,
            RangeBoundary upperBoundary) {

        this.coordinateName = coordinateName;
        this.lowerBoundary = lowerBoundary;
        this.upperBoundary = upperBoundary;
    }

    public boolean contains(
            double value,
            EvaluationContext context) {
        return false; // TODO
    }

    public String getCoordinateName() {
        return coordinateName;
    }

    public RangeBoundary getLowerBoundary() {
        return lowerBoundary;
    }

    public RangeBoundary getUpperBoundary() {
        return upperBoundary;
    }
}