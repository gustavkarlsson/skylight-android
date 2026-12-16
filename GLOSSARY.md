# Glossary

Skylight's domain vocabulary. Definitions are domain-only — implementation detail lives in the code, not here.

## factor

One of the four inputs that decide whether the aurora is visible: the Kp index, the geomagnetic location, the darkness, and the weather.

## score

How good conditions are for seeing the aurora, as a value from 0 to 1. Each factor normalizes its own raw value into a score, and the four scores combine into a single score. A score is not a probability — a score of 1 is not a guarantee.

## chance

A score bucketed into one of: none, low, medium, high. What the user is shown, and what the notification decision is made against.

## trigger level

The chance the user has asked to be notified at: low, medium, or high.

## report

The four factors' values at a single instant.

## forecast

One factor's values over a time range, from which the factor's value at any instant can be interpolated.

## forecast report

The factors' values over a time range, from which a report can be interpolated at any instant.

## outlook

What a factor's current value and near future say: its score, chart data, and takeaway.

## takeaway

What a factor's score or outlook means for seeing the aurora. Carried as structured data — a threshold, or a specific event such as a clearing time. The sentence is presentation.
