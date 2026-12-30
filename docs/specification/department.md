# Department Specification

## Purpose

Define the department hierarchy and the employee, job assignment, and shift schedule details associated with each department.

## Department Hierarchy

- A department is a node in a hierarchy.
- A department may have a parent department and may contain child departments.
- A department without a parent is a root node.
- Department relationships must not form cycles; a department cannot be its own ancestor.

## Department Details

A department may have department detail records. Each detail record associates:

- An employee.
- A job assignment, including the job rank used to determine department-head seniority.
- A shift schedule.
- A start date and an end date defining when the association is effective.
- An active flag indicating whether the detail is enabled.
- A flag indicating whether the employee in that detail is the department head.

Effective start and end values are calendar dates with no time component. If a date is derived from a timestamp, interpret the timestamp in the applicable time zone and use its calendar date. For an overnight shift, use the calendar date on which the shift starts as the effective date, not the date on which it ends.

The start date must not be after the end date. The active flag works alongside the effective date range: a detail is active only when its active flag is true and the date being evaluated falls within that range. An employee may be associated with only one department at a time; effective periods for that employee must not overlap across departments. The detail record's employee, job assignment, and shift schedule must refer to existing records.

## Department Head Rule

- A department detail may be marked as the department head.
- The job rank of the department head's job assignment must be the smallest rank among the job assignments in that department's details.
- Each department must have at least one active department head at all times. A detail counts as an active department head only when its active flag is true and its effective date range includes the date being evaluated.
- Exactly one department detail in a given department must be an active department head at any point in time.
- Job rank comparisons can include employees from multiple departments whose scheduled work periods overlap. Different departments may have department heads with the same smallest rank during concurrent work periods; each department's head must still have the smallest rank within its own department.
- When department details or job ranks change, the department-head rank rule must still hold.
