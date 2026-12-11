package imageEditor.validation;

import imageEditor.formula.ComparisonOperator;
import imageEditor.formula.CoordinateRange;
import imageEditor.formula.RangeBoundary;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RangeExpressionParser {

    private static final Pattern RANGE_PATTERN =
            Pattern.compile(
                    "^\\s*(.+?)\\s*"
                            + "(<=|<)\\s*"
                            + "([A-Za-z][A-Za-z0-9_]*)\\s*"
                            + "(<=|<)\\s*"
                            + "(.+?)\\s*$"
            );

    public CoordinateRange parse(
            String expression,
            String coordinateName) {

        Objects.requireNonNull(
                expression,
                "Range expression cannot be null."
        );

        Objects.requireNonNull(
                coordinateName,
                "Coordinate name cannot be null."
        );

        if (expression.isBlank()) {
            throw new IllegalArgumentException(
                    "Range expression cannot be blank."
            );
        }

        if (!coordinateName.equals("x")
                && !coordinateName.equals("y")) {

            throw new IllegalArgumentException(
                    "Coordinate name must be x or y."
            );
        }

        Matcher matcher =
                RANGE_PATTERN.matcher(expression);

        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "Invalid range expression: "
                            + expression
            );
        }

        String lowerExpression =
                matcher.group(1).trim();

        String lowerOperator =
                matcher.group(2);

        String parsedCoordinate =
                matcher.group(3);

        String upperOperator =
                matcher.group(4);

        String upperExpression =
                matcher.group(5).trim();

        if (!coordinateName.equals(parsedCoordinate)) {
            throw new IllegalArgumentException(
                    "Range uses coordinate "
                            + parsedCoordinate
                            + " instead of "
                            + coordinateName
            );
        }

        ComparisonOperator lowerBoundaryOperator =
                convertLowerOperator(lowerOperator);

        ComparisonOperator upperBoundaryOperator =
                convertUpperOperator(upperOperator);

        RangeBoundary lowerBoundary =
                new RangeBoundary(
                        lowerExpression,
                        lowerBoundaryOperator
                );

        RangeBoundary upperBoundary =
                new RangeBoundary(
                        upperExpression,
                        upperBoundaryOperator
                );

        return new CoordinateRange(
                coordinateName,
                lowerBoundary,
                upperBoundary
        );
    }

    private ComparisonOperator convertLowerOperator(
            String operator) {

        return switch (operator) {
            case "<" ->
                    ComparisonOperator.GREATER_THAN;

            case "<=" ->
                    ComparisonOperator.GREATER_THAN_OR_EQUAL;

            default ->
                    throw new IllegalArgumentException(
                            "Invalid lower-bound operator: "
                                    + operator
                    );
        };
    }

    private ComparisonOperator convertUpperOperator(
            String operator) {

        return switch (operator) {
            case "<" ->
                    ComparisonOperator.LESS_THAN;

            case "<=" ->
                    ComparisonOperator.LESS_THAN_OR_EQUAL;

            default ->
                    throw new IllegalArgumentException(
                            "Invalid upper-bound operator: "
                                    + operator
                    );
        };
    }
}