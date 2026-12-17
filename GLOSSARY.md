# Glossary

Skylight's domain vocabulary. Definitions are domain-only — implementation detail lives in the code, not here.

## Language

### Factors

**factor**:
One of the four inputs that decide whether the aurora is visible: the **Kp index**, the **geomagnetic location**, the **darkness**, and the **weather**.

**Kp index**:
The strength of geomagnetic activity, on a scale of 0 to 9. The raw input for how strong the aurora is.
_Avoid_: KP index

**geomagnetic location**:
How close the place is to the geomagnetic poles, as degrees from the geomagnetic equator. The raw input for where the aurora is relative to the user.
_Avoid_: geomagnetic position, geomag location

**darkness**:
How dark the sky is — whether the sun is far enough below the horizon. The raw input for whether the aurora can be seen against the sky.

**weather**:
How clear the sky is — the cloud cover. The raw input for whether the aurora can be seen through the clouds.

### Scoring and notification

**score**:
A value from 0 to 1 that says how good something is. A score is not a probability — a score of 1 is not a guarantee.

**activity score**:
The **score** of geomagnetic activity at the place — the **Kp index** score and **geomagnetic location** score multiplied. A strong aurora can be seen from further away, so neither says much on its own.

**combined score**:
The **score** of viewing conditions overall — the lowest of the **activity score**, the **darkness** score, and the **weather** score.

**limiting factor**:
The **factor** that holds the **combined score** back — the one behind its lowest part. Absent when the **chance** is high.

**chance**:
The **combined score** bucketed into one of: none, low, medium, high. What the user is shown, and what the **notification decision** is made against.

**trigger level**:
The **chance** the user has asked to be notified at: low, medium, or high.
_Avoid_: notification threshold

**notification decision**:
Whether to notify the user — the **chance** meeting or exceeding the **trigger level**.

### Reports and forecasts

**report**:
The four factors' values at a single instant.

**forecast**:
One factor's values over a time range, from which the factor's value at any instant can be interpolated.

**forecast report**:
The factors' values over a time range, from which a **report** can be interpolated at any instant.

**outlook**:
What's ahead for a factor — its current value and near future (when it gets dark, when the sky clears, a rising peak).

**takeaway**:
What a factor's current value or **outlook** means for seeing the aurora — a threshold or a specific event such as a clearing time. The sentence is presentation.
