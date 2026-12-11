package imageEditor.formula;

import java.util.Objects;

public class CoordinateRange {

    private final String coordinateName;
    private final RangeBoundary lowerBoundary;
    private final RangeBoundary upperBoundary;

    public CoordinateRange(
            String coordinateName,
            RangeBoundary lowerBoundary,
            RangeBoundary upperBoundary) {

        this.coordinateName = Objects.requireNonNull(
                coordinateName,
                "Coordinate name cannot be null."
        );

        this.lowerBoundary = Objects.requireNonNull(
                lowerBoundary,
                "Lower boundary cannot be null."
        );

        this.upperBoundary = Objects.requireNonNull(
                upperBoundary,
                "Upper boundary cannot be null."
        );
    }

    public boolean contains(
            double value,
            EvaluationContext context) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        double lowerValue =
                lowerBoundary.evaluate(context);

        double upperValue =
                upperBoundary.evaluate(context);

        boolean satisfiesLowerBoundary =
                lowerBoundary.isInclusive()
                        ? value >= lowerValue
                        : value > lowerValue;

        boolean satisfiesUpperBoundary =
                upperBoundary.isInclusive()
                        ? value <= upperValue
                        : value < upperValue;

        return satisfiesLowerBoundary
                && satisfiesUpperBoundary;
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