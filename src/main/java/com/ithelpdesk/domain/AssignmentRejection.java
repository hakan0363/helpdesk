package com.ithelpdesk.domain;

/** Why an assignment was rejected (SR-10). */
public enum AssignmentRejection {
	OWN_TICKET,
	NOT_QUALIFIED,
	CAPACITY_REACHED,
	SAME_TECHNICIAN
}
