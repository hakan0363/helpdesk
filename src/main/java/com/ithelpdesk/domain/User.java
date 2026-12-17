package com.ithelpdesk.domain;

/** A person who acts on a ticket, with the role that decides what they may do (SR-06). */
public record User(String id, Role role) {
}
