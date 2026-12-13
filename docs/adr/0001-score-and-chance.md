# Score and Chance

The app's central number — how good conditions are for seeing the aurora — was called `Chance`, but "chance" implies a probability, and a value of 1.0 is not a guarantee. We renamed the 0..1 value to `Score` and gave the name `Chance` to the banded enum (NONE/LOW/MEDIUM/HIGH) that users read and notifications decide against. The honest term lives on the internal number; the friendly term lives on the user-facing band.
