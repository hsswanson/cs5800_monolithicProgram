This is a weird little art program that I've had bouncing around in my head for a while.
It allows the user to apply colors algorithmically.
The user can create a fresh background or upload an image and then write algorithms that will adjust a R, G, or B value for each pixel in range.
Each formula is applied in order and can stack on top of each other.

Those labeled final are made from the existing code, rather than design.
In addition to constant, X, or Y values, the formulas can accept the following keywords.
            case "x" -> x;
            case "y" -> y;
            case "imageWidth" -> imageWidth;
            case "imageHeight" -> imageHeight;

            case "initialRed" -> initialRed;
            case "initialGreen" -> initialGreen;
            case "initialBlue" -> initialBlue;

            case "currentRed" -> currentRed;
            case "currentGreen" -> currentGreen;
            case "currentBlue" -> currentBlue;

With the way Symja works, the program will try to parse xy as a single string, so use your parentheses.


WARNING: THIS PROGRAM IS VERY SLOW. It is evaluating each pixel in the bitmap in series, once for each formula.
I shoulda used LWJGL for rendering.

Additional potential improvements:
improve the clunky UI
find the potential nonfunctional Observer
Add math functions to the Symja interpretation.